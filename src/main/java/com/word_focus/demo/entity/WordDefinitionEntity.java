package com.word_focus.demo.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "word")
@Getter
@Setter
public class WordDefinitionEntity {

    @Id
    //TODO
    //make sequence
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sky_eng_id", nullable = false)
    private String skyEngId;

    private Integer wordId;
    private String difficultyLevel;
    private String partOfSpeechCode;
    private String prefix;
    //create index
    private String text;
    private String soundUrl;
    private String transcription;
    private String mnemonics;
    private Timestamp updatedAt;
    private String translationText;
    private String translationNote;
    private String definitionText;
    private String definitionSoundUrl;

    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ExampleEntity> examples;

    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<MeaningEntity> meanings;

}
