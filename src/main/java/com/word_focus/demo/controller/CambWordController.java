package com.word_focus.demo.controller;

import com.word_focus.demo.entity.cambrige.CambWordEntity;
import com.word_focus.demo.parser.CambWordParsingService;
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
@RequestMapping("/api/camb")
@RequiredArgsConstructor
public class CambWordController {

    private final CambWordParsingService parsingService;

    @GetMapping("/parse")
    public ResponseEntity<String> parseCambWord(@RequestParam String word) {
        try {
            // Формируем URL
            String url = "https://dictionary.cambridge.org/dictionary/english-russian/" + word;

            // Загружаем HTML-документ с помощью Jsoup
            Document document = Jsoup.connect(url).get();

            // Парсим и сохраняем данные
            CambWordEntity savedWord = parsingService.parseWordPage(document, word);

            return ResponseEntity.ok("Слово '" + savedWord.getWord() + "' успешно обработано и сохранено.");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ошибка при подключении к Cambridge Dictionary: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ошибка при парсинге: " + e.getMessage());
        }
    }
}
