package com.word_focus.demo.repository;

import com.word_focus.demo.entity.MeaningEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MeaningRepository extends JpaRepository<MeaningEntity, Long> {
}
