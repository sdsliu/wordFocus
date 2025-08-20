package com.word_focus.demo.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Meaning {
    @JsonProperty("id")
    private int id;

    @JsonProperty("partOfSpeechCode")
    private String partOfSpeechCode;

    @JsonProperty("translation")
    private Translation translation;

    @JsonProperty("previewUrl")
    private String previewUrl;

    @JsonProperty("imageUrl")
    private String imageUrl;

    @JsonProperty("transcription")
    private String transcription;

    @JsonProperty("soundUrl")
    private String soundUrl;
}
