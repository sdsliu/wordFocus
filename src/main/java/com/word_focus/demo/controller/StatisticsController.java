package com.word_focus.demo.controller;

import com.word_focus.demo.repository.MeaningRepository;
import com.word_focus.demo.repository.WordDefinitionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatisticsController {

    private final WordDefinitionRepository wordDefinitionRepository;
    private final MeaningRepository meaningRepository;

    @Autowired
    public StatisticsController(WordDefinitionRepository wordDefinitionRepository, MeaningRepository meaningRepository) {
        this.wordDefinitionRepository = wordDefinitionRepository;
        this.meaningRepository = meaningRepository;
    }

    /**
     * Endpoint для получения количества записей в таблице WordDefinitionEntity.
     *
     * @return количество записей WordDefinitionEntity
     */
    @GetMapping("/word-definitions/count")
    public ResponseEntity<Long> getWordDefinitionsCount() {
        long count = wordDefinitionRepository.count();
        return ResponseEntity.ok(count);
    }

    /**
     * Endpoint для получения количества записей в таблице MeaningEntity.
     *
     * @return количество записей MeaningEntity
     */
    @GetMapping("/meanings/count")
    public ResponseEntity<Long> getMeaningsCount() {
        long count = meaningRepository.count();
        return ResponseEntity.ok(count);
    }
}
