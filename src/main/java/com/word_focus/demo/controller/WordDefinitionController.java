package com.word_focus.demo.controller;

import com.word_focus.demo.dto.WordMeaningDto;
import com.word_focus.demo.entity.WordDefinitionEntity;
import com.word_focus.demo.mappers.WordDefinitionMapper;
import com.word_focus.demo.service.WordDefinitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/words")
public class WordDefinitionController {

    private final WordDefinitionService wordDefinitionService;
    private final WordDefinitionMapper wordDefinitionMapper;

    @Autowired
    public WordDefinitionController(WordDefinitionService wordDefinitionService, WordDefinitionMapper wordDefinitionMapper) {
        this.wordDefinitionService = wordDefinitionService;
        this.wordDefinitionMapper = wordDefinitionMapper;
    }

    @GetMapping("/{skyEngId}")
    public ResponseEntity<WordMeaningDto> getWordBySkyEngId(@PathVariable String skyEngId) {
        WordMeaningDto word = wordDefinitionService.getWordBySkyEngId(skyEngId);
        if (word != null) {
            return ResponseEntity.ok(word);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/text/{text}")
    public ResponseEntity<WordMeaningDto> getWordByText(@PathVariable String text) {
        WordMeaningDto word = wordDefinitionService.getWordByText(text);
        if (word != null) {
            return ResponseEntity.ok(word);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/text-list/{text}")
    public ResponseEntity<List<WordMeaningDto>> getWordListByText(@PathVariable String text) {
        List<WordMeaningDto> wordList = wordDefinitionService.getWordListByText(text);

        if (!wordList.isEmpty()) {
            return ResponseEntity.ok(wordList);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.emptyList());
        }
    }
}
