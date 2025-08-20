package com.word_focus.demo.repository;

import com.word_focus.demo.entity.WordDefinitionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WordDefinitionRepository extends JpaRepository<WordDefinitionEntity, Long> {
    WordDefinitionEntity findBySkyEngId(String skyEngId);
    WordDefinitionEntity findByText(String text);
    Optional<WordDefinitionEntity> findFirstByText(String text);
    List<WordDefinitionEntity> findAllByText(String text);

    @Query("SELECT LOWER(w.text) FROM WordDefinitionEntity w")
    List<String> findAllHeadwordsLower();
}
