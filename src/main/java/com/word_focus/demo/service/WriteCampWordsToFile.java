package com.word_focus.demo.service;

import com.word_focus.demo.entity.cambrige.CambDefinition;
import com.word_focus.demo.entity.cambrige.CambWordEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.opencsv.CSVWriter;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Записывает список слов (CambWordEntity) в CSV: <основные поля слова> + <определения>.
 * Каждое слово – одна строка.
 */

@RequiredArgsConstructor
@Service
public class WriteCampWordsToFile {

    private static final int MAX_DEFINITIONS = 22;   // лимит определений в строке
    private static final int DEF_FIELDS      = 8;    // senseId + dbId + 6 полей

    private static final char DELIMITER = '#';

    private static final String[] BASIC_WORD_FIELDS = {
            "word_id",
            "word_text",
            "word_main_pos",
            "word_level",
            "word_translation",
            "present_participle",
            "past_tense",
            "past_participle"
    };

    /* ---------- публичный метод ---------- */
    @Transactional(readOnly = true)
    public void writeWordToFile(CambWordEntity word, String filePath) throws IOException {

        File csv = new File(filePath);
        if (!csv.exists()) {
            csv.getParentFile().mkdirs();
            Files.createFile(csv.toPath());
            writeHeader(csv);
        }

        try (CSVWriter w = new CSVWriter(
                Files.newBufferedWriter(csv.toPath(), StandardOpenOption.APPEND),
                DELIMITER,
                CSVWriter.NO_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                CSVWriter.DEFAULT_LINE_END)) {

            w.writeNext(buildCsvRecord(word));
        }
    }

    /* ---------- header ---------- */
    private void writeHeader(File csv) throws IOException {

        int total = BASIC_WORD_FIELDS.length + MAX_DEFINITIONS * DEF_FIELDS;
        String[] head = new String[total];
        int c = 0;

        /* базовые колонки */
        for (String h : BASIC_WORD_FIELDS) head[c++] = h;

        /* динамические по определениям */
        for (int i = 1; i <= MAX_DEFINITIONS; i++) {
            head[c++] = "def" + i + "_senseId";
            head[c++] = "def" + i + "_dbId";
            head[c++] = "def" + i + "_short";
            head[c++] = "def" + i + "_pos";
            head[c++] = "def" + i + "_level";
            head[c++] = "def" + i + "_translation";
            head[c++] = "def" + i + "_text";
        }

        try (CSVWriter w = new CSVWriter(
                Files.newBufferedWriter(csv.toPath(), StandardOpenOption.WRITE),
                DELIMITER,
                CSVWriter.NO_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                CSVWriter.DEFAULT_LINE_END)) {
            w.writeNext(head);
        }
    }

    /* ---------- строка CSV для слова ---------- */
    private String[] buildCsvRecord(CambWordEntity word) {

        String[] defCols = prepareDefinitionFields(word.getDefinitions());
        String[] row = new String[BASIC_WORD_FIELDS.length + defCols.length];
        int c = 0;

        row[c++] = value(word.getId());
        row[c++] = word.getWord();
        row[c++] = word.getPartOfSpeech();
        row[c++] = word.getLevel();
        row[c++] = word.getTranslation();
        row[c++] = word.getPresentParticiple();
        row[c++] = word.getPastTense();
        row[c++] = word.getPastParticiple();

        System.arraycopy(defCols, 0, row, c, defCols.length);
        return row;
    }

    /* ---------- собираем определения ---------- */
    private String[] prepareDefinitionFields(List<CambDefinition> defs) {
        String[] out = new String[MAX_DEFINITIONS * DEF_FIELDS];

        if (defs != null) {
            for (int i = 0; i < defs.size() && i < MAX_DEFINITIONS; i++) {
                CambDefinition d = defs.get(i);
                int base = i * DEF_FIELDS;

                out[base]     = d.getSenseId();             // senseId
                out[base + 1] = value(d.getId());          // внутренний id
                out[base + 2] = d.getShortDefinition();
                out[base + 3] = d.getPartOfSpeech();
                out[base + 4] = d.getLevel();
                out[base + 5] = d.getTranslation();
                out[base + 6] = d.getDefinition();
                /*  out[base + 7] оставляем пустым, если хотите резерв
                    либо уменьшите DEF_FIELDS до 7 и уберите эту ячейку */
            }
        }
        return out;
    }

    private static String value(Object o) {
        return o == null ? "" : o.toString();
    }
}

