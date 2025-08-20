package com.word_focus.demo.controller;

import com.word_focus.demo.dto.ImportResultDto;
import com.word_focus.demo.service.WordFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WordFileController {

    @Autowired
    private WordFileService wordFileService;

    @GetMapping("/import-words")
    public ResponseEntity<ImportResultDto> importWords(@RequestParam("filePath") String filePath) {
        ImportResultDto result = wordFileService.importWordsFromFile(filePath);
        return ResponseEntity.ok(result);  // Возвращаем результат в теле ответа
    }
}