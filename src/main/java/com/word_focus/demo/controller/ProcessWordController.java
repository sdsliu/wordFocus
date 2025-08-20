package com.word_focus.demo.controller;

import com.word_focus.demo.dto.ResponseDto;
import com.word_focus.demo.entity.WordEntity;
import com.word_focus.demo.mappers.WordMapper;
import com.word_focus.demo.service.WordSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/test")
public class ProcessWordController {

    @Autowired
    WordSearchService wordSearchService;

    @Autowired
    WordMapper wordMapper;

    @PostMapping("/add")
    public ResponseEntity<List<ResponseDto>> addWord(@RequestBody String text) {

        List<ResponseDto> responseDtoList = new ArrayList<>();

        try {

            for (String word : extractWords(text)) {
                WordEntity wordEntity = wordSearchService.getWordTranslation(word);
                if (wordEntity != null) {

                    ResponseDto dto = wordMapper.wordEntityToResponseDto(wordEntity);
                    responseDtoList.add(dto);
                } else {
                   //TODO
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        return ResponseEntity.ok(responseDtoList);
    }

    public List<String> extractWords(String text) {
        String regex = "\\b\\d{1,2}:\\d{2}(?::\\d{2})?\\b";
        String cleanedText = text.replaceAll(regex, "").trim();
        cleanedText = cleanedText.replaceAll("\\r?\\n", " ");
        cleanedText = cleanedText.replaceAll("[^\\w\\s']", "");
        String[] wordsArray = cleanedText.split("\\s+");
        return Arrays.asList(wordsArray);
    }
}