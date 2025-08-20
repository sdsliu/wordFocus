package com.word_focus.demo.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MeaningWithTranslationDto {
    private int meaningId;
    private String frequencyPercent;
    private String partOfSpeechAbbreviation;
    private TranslationDto translation;
}
