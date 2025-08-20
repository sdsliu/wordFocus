package com.word_focus.demo.controller;


import com.word_focus.demo.dto.ResponseDto;
import com.word_focus.demo.mappers.WordMapper;
import com.word_focus.demo.service.WordSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/words")
public class WordController {

    private static final Logger logger = LoggerFactory.getLogger(WordController.class);

    @Autowired
    private WordSearchService wordSearchService;

    @Autowired
    private WordMapper wordMapper;

    @GetMapping("/{word}")
    public ResponseEntity<List<ResponseDto>> getWord(@PathVariable String word) {
        try {
            var words = wordSearchService.getAllMeanings(word);

            if (!words.isEmpty()) {
                List<ResponseDto> responseDtos = wordMapper.wordEntitiesToResponseDtos(words);
                return ResponseEntity.ok(responseDtos);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
        } catch (Exception e) {
            logger.error("Error retrieving word: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<ResponseDto>> getAllWords() {
        try {
            var allWords = wordSearchService.getAllWords();

            if (!allWords.isEmpty()) {
                List<ResponseDto> responseDtos = wordMapper.wordEntitiesToResponseDtos(allWords);
                return ResponseEntity.ok(responseDtos);
            } else {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body(null);  // Возвращаем статус 204 (нет контента)
            }
        } catch (Exception e) {
            logger.error("Error retrieving all words: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}