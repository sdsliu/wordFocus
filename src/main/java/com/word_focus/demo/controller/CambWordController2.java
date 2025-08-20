package com.word_focus.demo.controller;

import com.word_focus.demo.entity.cambrige.CambWordEntity;
import com.word_focus.demo.parser.CambWordParsingService2;
import com.word_focus.demo.service.WriteCampWordsToFile;
import com.word_focus.demo.service.WriteExamplesToFile;
import com.word_focus.demo.service.WritePhrasalVerbsToFile;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/v2/camb")
@RequiredArgsConstructor
public class CambWordController2 {

    private final CambWordParsingService2 parsingService;
    private final WriteCampWordsToFile    csvWriter;
    private final WritePhrasalVerbsToFile pvWriter;
    private final WriteExamplesToFile exWriter;

    /** Путь к итоговому CSV  */
    private static final String CSV_PATH = "data/cambridge_words.csv";
    private static final String CSV_PV_PATH = "data/cambridge_phrasal_verbs.csv";
    private static final String CSV_EX_PATH = "data/cambridge_examples_verbs.csv";
    private static final String CSV_IDIOMS_PATH = "data/cambridge_idioms.csv";

    @GetMapping("/parse")
    public ResponseEntity<String> parseCambWord(@RequestParam String word) {
        try {

            String url = "https://dictionary.cambridge.org/dictionary/english-russian/" + word;

            /* ---------- 1.  Jsoup GET ---------------------------- */
            long t0 = System.currentTimeMillis();
            Document doc = Jsoup.connect(url).get();
            System.out.printf("download html   = %d ms%n", System.currentTimeMillis() - t0);

            /* ---------- 2.  парсинг страницы -------------------- */
            t0 = System.currentTimeMillis();
            CambWordEntity entity = parsingService.parseWordPage(doc, word);
            System.out.printf("parse + save    = %d ms%n", System.currentTimeMillis() - t0);

            /* ---------- 3.  запись в CSV ------------------------ */
            t0 = System.currentTimeMillis();
            csvWriter.writeWordToFile(entity, CSV_PATH);
            pvWriter.writePVsToFile(entity, CSV_PV_PATH);
            exWriter.writeExamplesToFile(entity, CSV_EX_PATH);
            System.out.printf("write csv       = %d ms%n", System.currentTimeMillis() - t0);


            return ResponseEntity.ok(
                    "Слово «" + entity.getWord() + "» успешно сохранено в CSV → " + CSV_PATH);
        } catch (IOException ioe) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Ошибка подключения к Cambridge: " + ioe.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Не удалось обработать слово: " + ex.getMessage());
        }
    }
}
