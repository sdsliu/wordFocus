package com.word_focus.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "words")
@Setter
@Getter
public class WordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String text;

    private String translation;

    private String note;

    private String transcription;

    private String partOfSpeechCode;

    //A1, A2, B1, B2, C1
    private String wordLevel;

    private String imageUrl;

    private String soundUrl;
}