package com.word_focus.demo.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class WordMeaningDto {
    private String id;
    private Integer wordId;
    private String difficultyLevel;
    private String partOfSpeechCode;
    private String prefix;
    private String text;
    private String soundUrl;
    private String transcription;
    private String mnemonics;
    private String updatedAt;
    private TranslationDto translation;
    private DefinitionDto definition;
    private List<MeaningWithTranslationDto> meaningsWithSimilarTranslation;
    private List<ExampleDto> examples;
}
