package com.word_focus.demo.controller;

import com.word_focus.demo.service.ImportCambridgeWordsCsv;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 *  REST-контроллер: импортирует cambridge_words.csv в базу.
 *
 *  ▸ GET  /api/camb/import                  – импорт из пути по-умолчанию
 *  ▸ POST /api/camb/import?file=/path/…csv  – импорт из указанного CSV
 */
@RestController
@RequestMapping("/api/camb")
@RequiredArgsConstructor
public class CambCsvImportController {

    private final ImportCambridgeWordsCsv importer;

    @PostMapping("/import")
    public ResponseEntity<String> importFromPath(@RequestParam("file") String file) {

        Path path = Path.of(file);

        /* ---- 1. Проверяем, существует ли файл ---- */
        if (Files.notExists(path)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)   // 400
                    .body("Файл не найден: " + path.toAbsolutePath());
        }

        /* ---- 2. Есть ли права на чтение ---- */
        if (!Files.isReadable(path)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)     // 403
                    .body("Нет прав на чтение: " + path.toAbsolutePath());
        }


        /* ---- 3. Импортируем ---- */
        try {
            long t0 = System.currentTimeMillis();
            importer.importFile(path);
            long ms = System.currentTimeMillis() - t0;
            return ResponseEntity.ok("Импорт завершён за " + ms + " ms из файла: " + path);
        } catch (IOException ioe) {
            // проблемы чтения CSV-формата
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY) // 422
                    .body("Ошибка чтения CSV: " + ioe.getMessage());
        } catch (Exception e) {
            // любая другая непредвиденная ошибка
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR) // 500
                    .body("Импорт прерван: " + e.getMessage());
        }
    }
}
