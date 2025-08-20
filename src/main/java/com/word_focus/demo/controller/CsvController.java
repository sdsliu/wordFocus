package com.word_focus.demo.controller;

import com.word_focus.demo.service.CsvToDatabaseService;
import com.word_focus.demo.service.CsvToDatabaseServiceV2;
import com.word_focus.demo.service.CsvToDatabaseServiceV3;
import com.word_focus.demo.service.CsvToDatabaseServiceV4;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

/**
 *  Контроллер­-обёртка для импорта CSV-файлов в базу.
 *
 *  ┌───────────────────────────────────────────────────────────┐
 *  │  POST /api/csv/import?filePath=…         – один файл      │
 *  │  POST /api/csv/import/v2  – v2-сервис                     │
 *  │  POST /api/csv/import/v3  – v3-сервис                     │
 *  │  POST /api/csv/import/v4  – v4-сервис                     │
 *  │  POST /api/csv/import/auto                – все файлы     │
 *  └───────────────────────────────────────────────────────────┘
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/csv")
public class CsvController {

    /* === сервисы ======================================================= */
    private final CsvToDatabaseService   csvServiceV1;
    private final CsvToDatabaseServiceV2 csvServiceV2;
    private final CsvToDatabaseServiceV3 csvServiceV3;
    private final CsvToDatabaseServiceV4 csvServiceV4;

    /* === настройки авто-импорта (подтягиваются из application*.properties) */
    @Value("${app.csv.import.dir:.}")          // каталог, по-умолчанию «текущий»
    private String csvDirProp;

    @Value("${app.csv.import.prefix:path_to_your_file}")
    private String prefix;

    private static final String EXT = ".csv";

    /* ──────────────────────  v1  ────────────────────── */
    @PostMapping("/import")
    public ResponseEntity<String> importCsvV1(@RequestParam("filePath") String file) {
        return importSingle(csvServiceV1, file);
    }

    /* ──────────────────────  v2  ────────────────────── */
    @PostMapping("/import/v2")
    public ResponseEntity<String> importCsvV2(@RequestParam("filePath") String file) {
        return importSingle(csvServiceV2, file);
    }

    /* ──────────────────────  v3  ────────────────────── */
    @PostMapping("/import/v3")
    public ResponseEntity<String> importCsvV3(@RequestParam("filePath") String file) {
        return importSingle(csvServiceV3, file);
    }

    /* ──────────────────────  v4  ────────────────────── */
    @PostMapping("/import/v4")
    public ResponseEntity<String> importCsvV4(@RequestParam("filePath") String file) {
        return importSingle(csvServiceV4, file);
    }

    /* ──────────────────────  AUTO  ───────────────────── */
    @PostMapping("/import/auto")
    public ResponseEntity<String> importCsvAuto() {

        Path csvDir = Paths.get(csvDirProp);          // каталог импорта
        if (Files.notExists(csvDir) || !Files.isDirectory(csvDir)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Каталог не найден: " + csvDir.toAbsolutePath());
        }

        /* --- ищем PREFIX*.csv --- */
        List<Path> files;
        try {
            files = Files.list(csvDir)
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString().toLowerCase();
                        return name.startsWith(prefix.toLowerCase()) && name.endsWith(EXT);
                    })
                    .sorted()
                    .collect(Collectors.toList());
        } catch (IOException io) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ошибка сканирования каталога: " + io.getMessage());
        }

        if (files.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Нет файлов " + prefix + "*" + EXT + " в " + csvDir.toAbsolutePath());
        }

        /* --- обрабатываем по очереди v4-сервисом --- */
        long t0 = System.currentTimeMillis();
        int ok = 0;

        for (Path f : files) {
            try {
                csvServiceV4.saveWordsFromCsv(f.toString());
                ok++;
            } catch (RuntimeException ex) {
                log.error("Файл {} не обработан: {}", f, ex.getMessage(), ex);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Ошибочный файл: " + f.getFileName() + " – " + ex.getMessage());
            }
        }
        long ms = System.currentTimeMillis() - t0;
        return ResponseEntity.ok("Импортировано " + ok + " файлов за " + ms + " ms из " + csvDir.toAbsolutePath());
    }

    /* ================================================================ */
    /* =====================   PRIVATE HELPERS   ====================== */
    /* ================================================================ */
    private ResponseEntity<String> importSingle(Object service, String filePath) {
        try {
            if (service instanceof CsvToDatabaseService   s) s.saveWordsFromCsv(filePath);
            if (service instanceof CsvToDatabaseServiceV2 s) s.saveWordsFromCsv(filePath);
            if (service instanceof CsvToDatabaseServiceV3 s) s.saveWordsFromCsv(filePath);
            if (service instanceof CsvToDatabaseServiceV4 s) s.saveWordsFromCsv(filePath);

            return ResponseEntity.ok("CSV успешно загружен: " + filePath);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ошибка обработки CSV: " + e.getMessage());
        }
    }
}