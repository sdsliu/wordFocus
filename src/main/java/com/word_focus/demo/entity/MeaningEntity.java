package com.word_focus.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "meanings")
@Getter
@Setter
public class MeaningEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "word_id", nullable = false)
    private WordDefinitionEntity word;  // Исправлено на WordDefinitionEntity

    @Column(name = "meaning_id")
    private Long meaningId;

    @Column(name = "frequency_percent")
    private String frequencyPercent;

    @Column(name = "part_of_speech_abbreviation")
    private String partOfSpeechAbbreviation;

    @Column(name = "translation_text", nullable = false)
    private String translationText;

    @Column(name = "translation_note")
    private String translationNote;
}
