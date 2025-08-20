package com.word_focus.demo.service;

import com.opencsv.CSVWriter;
import com.word_focus.demo.entity.cambrige.*;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WriteExamplesToFile {

    /* ── настройки ─────────────────────────────────────────── */
    private static final int  MAX_EX = 40;                // 40 примеров ⇒ 80 колонок
    private static final char DELIM   = '#';
    private static final String[] HEADER = buildHeader();

    /*──────────────────────────────────────────────────────────*/
    @Transactional(readOnly = true)
    public void writeExamplesToFile(CambWordEntity word, String filePath) throws IOException {

        /* --- 0.  ничего сохранять? ---------------------------------- */
        if (word.getDefinitions().isEmpty()) return;                 // нет sense-ов

        /* --- 1. собираем ВСЕ примеры слова -------------------------- */
        List<Pair> list = new ArrayList<>();

        for (CambDefinition def : word.getDefinitions()) {
            for (CambExample ex : def.getExamples()) {
                list.add(new Pair(def.getSenseId(), ex.getExample()));
            }
        }
        for (CambExample ex : word.getWordExamples()) {              // без senseId
            list.add(new Pair("", ex.getExample()));
        }

        if (list.isEmpty()) return;                                  // примеров нет

        /* --- 2. ensure CSV file exists + header -------------------- */
        Path path = Paths.get(filePath);
        if (Files.notExists(path)) {
            Files.createDirectories(path.getParent());
            try (CSVWriter w = writer(path, StandardOpenOption.CREATE)) {
                w.writeNext(HEADER);
            }
        }

        /* --- 3. порядковый номер (строка без учёта header) ---------- */
        long num = Files.lines(path).count();   // header = строка 0

        /* --- 4. формируем строку ------------------------------------ */
        String[] row = new String[2 + MAX_EX * 2];
        row[0] = String.valueOf(num);
        row[1] = word.getWord();

        int col = 0;
        for (Pair p : list) {
            if (col >= MAX_EX) break;
            row[2 + col * 2]     = p.senseId();
            row[2 + col * 2 + 1] = p.example();
            col++;
        }

        /* --- 5. пишем ------------------------------------------------ */
        try (CSVWriter w = writer(path, StandardOpenOption.APPEND)) {
            w.writeNext(row);
        }
    }

    /* ── helpers ──────────────────────────────────────────────*/
    private static CSVWriter writer(Path p, StandardOpenOption opt) throws IOException {
        return new CSVWriter(
                Files.newBufferedWriter(p, opt, StandardOpenOption.WRITE),
                DELIM,
                CSVWriter.NO_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                CSVWriter.DEFAULT_LINE_END);
    }

    private static String[] buildHeader() {
        String[] h = new String[2 + MAX_EX * 2];
        h[0] = "num";
        h[1] = "word_text";
        for (int i = 0; i < MAX_EX; i++) {
            h[2 + i * 2]     = "sense_id" + (i + 1);
            h[2 + i * 2 + 1] = "example"  + (i + 1);
        }
        return h;
    }

    /** простая пара senseId-example */
    private record Pair(String senseId, String example) { }
}


