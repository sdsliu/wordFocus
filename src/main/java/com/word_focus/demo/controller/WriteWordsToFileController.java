package com.word_focus.demo.controller;


import com.word_focus.demo.service.FastWordDefinitionWriterService;
import com.word_focus.demo.service.WordDefinitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/write-to-file")
public class WriteWordsToFileController {

    @Autowired
    WordDefinitionService wordDefinitionService;

    @Autowired
    FastWordDefinitionWriterService fastWordDefinitionWriterService;

    @GetMapping("")
    public void getWord(@RequestParam("filePath") String filePath,
                        @RequestParam(value = "from", required = false) Integer from,
                        @RequestParam(value = "to", required = true) Integer to) {
        wordDefinitionService.fetchAndSaveMeanings(filePath, from, to);
    }

    @GetMapping("/batch")
    public void getWordWithBatch() {
        fastWordDefinitionWriterService.fetchAndSaveMeaningsParallel(210000);
    }
}