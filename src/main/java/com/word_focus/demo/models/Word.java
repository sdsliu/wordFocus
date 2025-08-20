package com.word_focus.demo.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class Word {
    @JsonProperty("id")
    private int id;

    @JsonProperty("text")
    private String text;

    @JsonProperty("meanings")
    private List<Meaning> meanings;
}