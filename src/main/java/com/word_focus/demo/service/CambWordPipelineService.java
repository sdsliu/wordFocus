package com.word_focus.demo.service;

import com.word_focus.demo.entity.cambrige.CambWordEntity;
import com.word_focus.demo.parser.CambWordParsingService2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CambWordPipelineService {

    private final CambWordParsingService2 parsingService;
    private final WriteCampWordsToFile    csvWriter;
    private final WritePhrasalVerbsToFile pvWriter;
    private final WriteExamplesToFile     exWriter;

    /* итоговые CSV-файлы */
    private static final Path WORDS_CSV = Path.of("data", "cambridge_words.csv");
    private static final Path PV_CSV    = Path.of("data", "cambridge_phrasal_verbs.csv");
    private static final Path EX_CSV    = Path.of("data", "cambridge_examples.csv");

    @Transactional
    public String process(String headword) throws Exception {

        StringBuilder report = new StringBuilder();       // собираем мини-отчёт

        /* 0. слово уже в базе? → пропускаем сразу */
        if (parsingService.isWordExists(headword)) {
            return "«" + headword + "» уже сохранено – пропущено.";
        }

        /* 1. грузим страницу Cambridge ------------------------------------------------ */
        long t = System.currentTimeMillis();
        Document doc = Jsoup.connect(
                "https://dictionary.cambridge.org/dictionary/english-russian/" + headword
        ).get();
        log.info("download html   = {} ms", System.currentTimeMillis() - t);

        /* 2. парсим и сохраняем в БД --------------------------------------------------- */
        t = System.currentTimeMillis();
        CambWordEntity entity = parsingService.parseWordPage(doc, headword);
        log.info("parse + save    = {} ms", System.currentTimeMillis() - t);


//        List<String> suggestions;
        /* 2.a  — если перевод найден, сразу пишем файлы и выходим ---------------------- */
        if (entity.getTranslation() != null && !entity.getTranslation().isBlank()) {
            writeAllCsv(entity);                         // ↓ см. приватный метод
            return "✓ «" + headword + "» сохранено.";
        }

        /* 3.1 suggestions ---------------------------------------------------- */
        List<String> suggestionsRaw = parsingService.getSuggestions(headword);

// ↓↓↓ выводим «как есть»
        System.out.println("Для слова: " + headword +  " Suggestions (HTML): " + suggestionsRaw);

// защита от null
        List<String> suggestions = suggestionsRaw == null
                ? Collections.emptyList()
                : parsingService.filterUnknownLemmas(suggestionsRaw);

// ↓↓↓ выводим после фильтра
        System.out.println("Suggestions (todo): " + suggestions);

        if (suggestions.isEmpty()) {
            report.append("  нет подходящих suggestions.");
            return report.toString();
        }

        /* 3.2  — обрабатываем максимум первые 10 слов --------------------- */
        int limit = Math.min(5, suggestions.size());

        for (int i = 0; i < limit; i++) {
            String lemma = suggestions.get(i);

            /* пауза 1 с перед запросом */
            try { TimeUnit.SECONDS.sleep(1); }
            catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Импорт прерван (Interrupted)", ie);
            }

            try {
                // 3.2.1 скачать и распарсить
                Document lemDoc = Jsoup.connect(
                        "https://dictionary.cambridge.org/dictionary/english-russian/" + lemma
                ).get();
                CambWordEntity lemEntity = parsingService.parseWordPage(lemDoc, lemma);

                // 3.2.2 записать
                if (lemEntity.getTranslation() == null ||
                        lemEntity.getTranslation().isBlank()) {

                    csvWriter.writeWordToFile(lemEntity, WORDS_CSV.toString());
                    report.append("  ✗ «").append(lemma).append("» без перевода – пропущено.\n");
                } else {
                    writeAllCsv(lemEntity);
                    report.append("  ✓ «").append(lemma).append("» сохранено.\n");
                }

            } catch (Exception ex) {
                report.append("  ✗ «").append(lemma)
                        .append("» ошибка: ").append(ex.getMessage()).append('\n');
                log.error("✗ «{}» suggestion – {}", lemma, ex.getMessage());
            }
        }
        return report.toString().trim();
    }

    /* ----------------- helpers ---------------------------------------------------- */
    private void writeAllCsv(CambWordEntity e) throws IOException {
        csvWriter.writeWordToFile   (e, WORDS_CSV.toString());
        pvWriter .writePVsToFile    (e, PV_CSV   .toString());
        exWriter .writeExamplesToFile(e, EX_CSV   .toString());
    }
}