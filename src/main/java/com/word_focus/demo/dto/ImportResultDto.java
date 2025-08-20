package com.word_focus.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class ImportResultDto {
    private int insertedRecordsCount;
    private long duration;
}
