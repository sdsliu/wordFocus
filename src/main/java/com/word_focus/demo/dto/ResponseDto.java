package com.word_focus.demo.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseDto {
    private String word;
    private String translation;
    private String transcription;
    private String partOfSpeechCode;
    private String imageUrl;
    private String soundUrl;
}