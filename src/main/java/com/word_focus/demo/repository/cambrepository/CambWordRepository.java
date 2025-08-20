package com.word_focus.demo.repository.cambrepository;

import com.word_focus.demo.entity.cambrige.CambWordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CambWordRepository extends JpaRepository<CambWordEntity, Long> {
    boolean existsByWordIgnoreCase(String word);

    /**
     * отдать ВСЕ леммы в нижнем регистре (без лишних колонок)
     * nativeQuery — чтобы читать напрямую, без проекции сущности
     */
    @Query(
            value = "SELECT LOWER(word) FROM camb_words",   // plain SQL
            nativeQuery = true)
    List<String> findAllHeadwordsLower();

    boolean existsByWordIgnoreCaseAndTranslationIsNotNullAndTranslationNot(String word, String blank);

    Optional<CambWordEntity> findFirstByWordIgnoreCase(String word);


    @Query(value = """
            select exists(
                select 1 from camb_words
                where upper(word) = upper(:word)
            )
            """, nativeQuery = true)
    boolean existsIgnoreCase(@Param("word") String word);
}
