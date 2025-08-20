package com.word_focus.demo.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Translation {
    @JsonProperty("text")
    private String text;

    @JsonProperty("note")
    private String note;
}
