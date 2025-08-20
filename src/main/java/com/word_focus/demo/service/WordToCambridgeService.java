package com.word_focus.demo.service;

import com.word_focus.demo.entity.WordDefinitionEntity;
import com.word_focus.demo.entity.cambrige.CambWordEntity;
import com.word_focus.demo.repository.WordDefinitionRepository;
import com.word_focus.demo.repository.cambrepository.CambWordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Сервис-«мост» SkyEng → Cambridge.<br>
 * 1. Сначала подхватывает все CSV (*cambridge_words*.csv) и импортирует их в БД
 *    через {@link ImportCambridgeWordsCsv}.<br>
 * 2. Затем бежит по таблице <code>word_definition</code> пачками по 50,
 *    для каждой леммы запускает {@link CambWordPipelineService}.<br>
 * 3. Дубли (уже импортированные или обработанные ранее в рамках текущего
 *    запуска) пропускаются без задержек.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WordToCambridgeService {

    private final WordDefinitionRepository wordRepo;
    private final CambWordRepository cambRepo;
    private final CambWordPipelineService pipeline;
    private final ImportCambridgeWordsCsv csvImporter;

    /* ---------------- config ---------------- */
    @Value("${app.cambridge.delay-ms:3000}")
    private long delayMs;                                   // pause after successful external fetch

    private static final int PAGE_SIZE   = 50;
    private static final Path CSV_DIR    = Path.of("data");
    private static final String CSV_PREFIX = "cambridge_words";
    private static final String CSV_EXT    = ".csv";

    private static final String EXAMPLES_PREFIX = "cambridge_examples";

    /* ============================================================ */
    @Transactional
    public void syncAllWords() {

        // 1) ensure CSV already imported into DB so we do not duplicate
        importCsvDirectory();

        // 2) fetch all head‑words already in camb_words table (lower‑cased)
        Set<String> seen = new HashSet<>(cambRepo.findAllHeadwordsLower());
        log.info("В Cambridge‑таблице уже {} слов – пропускаем их.", seen.size());

        int ok = 0, skip = 0, fail = 0;
        int pageNo = 0;

        while (true) {
            Page<WordDefinitionEntity> page = wordRepo.findAll(PageRequest.of(pageNo, PAGE_SIZE));
            if (page.isEmpty()) break;
            pageNo++;

            // convert page to unique set of lemmas (lower‑case, trimmed)
            Set<String> lemmas = page.stream()
                    .map(e -> Optional.ofNullable(e.getText()).orElse(""))
                    .map(String::trim)
                    .map(String::toLowerCase)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());

            // remove those that are already present → only new ones remain
            lemmas.removeIf(seen::contains);

            for (String lemma : lemmas) {
                // add into seen immediately to avoid duplicates within same run
                seen.add(lemma);
                try {
                    String res = pipeline.process(lemma);
                    log.info(res);


                    if (res.startsWith("✓")) {
                        sleepIfNeeded();
                        ok++;
                    } else {
                        // pipeline returned "пропущено" (нет перевода и т.п.)
                        skip++;
                    }
                } catch (Exception ex) {
                    fail++;
                    log.error("✗ «{}» – {}", lemma, ex.getMessage());
                }
            }
        }
        log.info("Импорт завершён: ok={}, skip={}, fail={}", ok, skip, fail);
    }

    /* ---------------- internal helpers ---------------- */
    public void importCsvDirectory() {

        if (Files.notExists(CSV_DIR) || !Files.isDirectory(CSV_DIR)) {
            log.warn("Каталог CSV «{}» не найден – импорт CSV пропущен.",
                    CSV_DIR.toAbsolutePath());
            return;
        }

        try (Stream<Path> files = Files.list(CSV_DIR)) {
            files.filter(Files::isRegularFile)
                    .filter(p -> {
                        String n = p.getFileName().toString().toLowerCase();
                        return n.startsWith(CSV_PREFIX.toLowerCase()) && n.endsWith(CSV_EXT);
                    })
                    .sorted()                               // алфавитный порядок
                    .forEach(p -> {
                        try {
                            csvImporter.importFile(p);      // ← существующий метод
                        } catch (Exception ex) {
                            log.error("Не удалось импортировать «{}»: {}", p, ex.getMessage());
                        }
                    });
        } catch (IOException ioe) {
            log.error("Ошибка сканирования CSV-каталога: {}", ioe.getMessage());
        }
    }

    public void importExamplesCsvDirectory() {

        if (Files.notExists(CSV_DIR) || !Files.isDirectory(CSV_DIR)) {
            log.warn("Каталог CSV «{}» не найден – импорт примеров пропущен.",
                    CSV_DIR.toAbsolutePath());
            return;
        }

        try (Stream<Path> files = Files.list(CSV_DIR)) {
            files.filter(Files::isRegularFile)
                    .filter(p -> {
                        String n = p.getFileName().toString().toLowerCase();
                        return n.startsWith(EXAMPLES_PREFIX) && n.endsWith(CSV_EXT);
                    })
                    .sorted()                                   // алфавитный порядок
                    .forEach(p -> {
                        try {
                            csvImporter.importExamplesFile(p);     // <-- новый импортёр
                        } catch (Exception ex) {
                            log.error("Не удалось импортировать примеры «{}»: {}",
                                    p, ex.getMessage());
                        }
                    });
        } catch (IOException ioe) {
            log.error("Ошибка сканирования CSV-каталога: {}", ioe.getMessage());
        }
    }

    private void sleepIfNeeded() {
        if (delayMs <= 0) return;
        try {
            TimeUnit.MILLISECONDS.sleep(delayMs);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Импорт прерван (Interrupted)", ie);
        }
    }
}

