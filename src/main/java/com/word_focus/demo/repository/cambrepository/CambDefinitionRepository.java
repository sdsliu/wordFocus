package com.word_focus.demo.repository.cambrepository;

import com.word_focus.demo.entity.cambrige.CambDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CambDefinitionRepository extends JpaRepository<CambDefinition, Long> {
    Optional<CambDefinition> findByWordIdAndSenseId(Long wordId, String senseId);
}
