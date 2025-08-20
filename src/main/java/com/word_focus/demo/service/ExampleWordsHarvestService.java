package com.word_focus.demo.service;

import com.word_focus.demo.entity.cambrige.CambExample;
import com.word_focus.demo.repository.cambrepository.CambExampleRepository;
import com.word_focus.demo.repository.cambrepository.CambWordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExampleWordsHarvestService {

    /* ------------------------------------------------- настройки --- */

    /** Слова‑стоперы (артикли, предлоги, местоимения, …) */
    private static final Set<String> STOP_WORDS = Set.of(
            /* местоимения */ "i","me","my","mine","you","your","yours","he","him","his",
            "she","her","hers","it","its","we","us","our","ours","they","them","their","theirs",
            /* служебные слова */ "the","a","an","and","or","but","so","if","than","that","this",
            "those","these","in","on","at","by","with","from","for","to","of","as","about","over",
            "into","up","down","out","off","after","before","during","between","through",
            /* вспом./модальные */ "am","is","are","was","were","be","been","being","do","does",
            "did","doing","can","could","shall","should","will","would","may","might","must",
            "have","has","had","having",
            /* частицы/наречия */ "not","no","yes","well","very","just","also","too","only",
            "even","still","then","now","here","there","how","why","when","where","let","lets",
            "let's","one","two","three","such","each","every","both","either","neither","whether",
            "because","although","though"
    );

    /** Сколько строк примеров берём за один SELECT */
    private static final int PAGE_SIZE = 2_000;

    /** Сколько «редких» слов импортируем за один проход */
    private static final int TARGET = 100;

    /** Регекс для сплитования строки‑примера */
    private static final Pattern SPLIT_RE = Pattern.compile("[\\p{Punct}\\s/]+");

    /* ------------------------------------------------- внедрение --- */

    private final CambExampleRepository   exRepo;
    private final CambWordRepository      wordRepo;
    private final CambWordPipelineService pipeline;

    /* =============================================================== */

    /**
     * Главный цикл: листаем таблицу примеров, собираем слова в bucket,
     * раз в {@value #TARGET} штук вызываем {@link #importBatch(Set)}.
     */
    public void importFromExamples() {

        Set<String> bucket = new HashSet<>(TARGET * 2); // небольшой запас
        int page = 0;

        while (true) {

            Page<CambExample> portion =
                    exRepo.findAll(PageRequest.of(page++, PAGE_SIZE));

            if (portion.isEmpty()) {          // примеры закончились
                importBatch(bucket);           // заливаем «хвост», если остался
                break;
            }

            portion.getContent()
                    .forEach(ex -> extractWords(ex.getExample(), bucket));

            if (bucket.size() >= TARGET) {
                importBatch(bucket);
                bucket.clear();
            }
        }
    }

    /* ------------------------------------------------- helpers --- */

    /**
     * Импортирует слова из bucket и пишет красивый лог‑строку формата
     * {@code unique: N | in‑db: K | new: M}.
     */
    private void importBatch(Set<String> bucket) {

        if (bucket.isEmpty()) return;

        List<String> newWords = bucket.stream()
                .filter(w -> !wordRepo.existsByWordIgnoreCase(w))
                .toList();

        log.info("unique: {} | in‑db: {} | new: {}",
                bucket.size(), bucket.size() - newWords.size(), newWords.size());

        newWords.forEach(w -> {
            try {
                pipeline.process(w);                 // внутри есть @Transactional
            } catch (Exception e) {
                log.error("✗  {} – {}", w, e.getMessage());
            }
        });
    }

    /**
     * Разбираем один пример и кладём «редкие» слова в bucket.
     * <p>— режем по пробелам, пунктуации и «/»;<br>
     * — убираем окончания 's, 've, n't и т.д.;<br>
     * — фильтруем по длине & STOP_WORDS.</p>
     */
    private void extractWords(String example, Set<String> bucket) {

        for (String raw : SPLIT_RE.split(example.toLowerCase(Locale.ROOT))) {

            if (raw.isBlank()) continue;

            // режем типичные сокращения в конце слова
            String w = raw.replaceAll("(?i)'(s|t|d|ll|re|ve|m|nt)$", "");

            if (w.length() < 2) continue;
            if (STOP_WORDS.contains(w)) continue;

            bucket.add(w);
        }
    }
}
