package com.word_focus.demo.controller;


import com.word_focus.demo.parser.CambWordParsingService2;
import com.word_focus.demo.service.CambWordPipelineService;
import com.word_focus.demo.service.ExampleWordsHarvestService;
import com.word_focus.demo.service.WordToCambridgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v3/camb")
@RequiredArgsConstructor
public class CambWordController3 {

    private final CambWordPipelineService pipeline;
    private final WordToCambridgeService dbSync;
    private final CambWordParsingService2 parsingService;
    private final ExampleWordsHarvestService exampleWordsHarvestService;


    /** ручной запуск по одному слову */
    @GetMapping("/parse")
    public ResponseEntity<String> parseWord(@RequestParam String word) {
        try {
            String msg = pipeline.process(word);
            return ResponseEntity.ok(msg);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body("Ошибка: " + ex.getMessage());
        }
    }

    /** обрабатывает все записи в таблице words */
    @PostMapping("/sync-db")
    public ResponseEntity<String> syncAll() {
        dbSync.syncAllWords();
        return ResponseEntity.ok("Синхронизация запущена, смотрите логи.");
    }

    @GetMapping("/suggestions")
    public ResponseEntity<?> getSuggestions(@RequestParam String word) {

        try {
//            // URL формата: https://dictionary.cambridge.org/search/english-russian/direct/?q=<word>
//            Document doc = Jsoup.connect(
//                    "https://dictionary.cambridge.org/search/english-russian/direct/?q=" +
//                            URLEncoder.encode(word, StandardCharsets.UTF_8)
//            ).get();

            List<String> suggestions = parsingService.getSuggestions(word);

            return suggestions.isEmpty()
                    ? ResponseEntity.status(HttpStatus.NO_CONTENT).build()
                    : ResponseEntity.ok(suggestions);

        } catch (IOException io) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Не удалось загрузить страницу Cambridge: " + io.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body("Ошибка: " + ex.getMessage());
        }
    }


    @PostMapping("/import-csv")
    public ResponseEntity<String> importCsv() {
        try {
            dbSync.importCsvDirectory();
            return ResponseEntity.ok("Импорт CSV запущен, смотрите логи.");
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body("Ошибка: " + ex.getMessage());
        }
    }

    @PostMapping("/import-examples-csv")
    public ResponseEntity<String> importExamplesCsv() {
        try {
            dbSync.importExamplesCsvDirectory();
            return ResponseEntity.ok("Импорт CSV запущен, смотрите логи.");
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body("Ошибка: " + ex.getMessage());
        }
    }


    @PostMapping("/import-rare")
    public ResponseEntity<String> importRareWords() {
        exampleWordsHarvestService.importFromExamples();
        return ResponseEntity.ok("Импорт редких слов запущен — см. логи.");
    }
}
