package com.word_focus.demo.service;

import com.opencsv.CSVWriter;
import com.word_focus.demo.entity.cambrige.CambWordEntity;
import com.word_focus.demo.entity.cambrige.PhrasalVerb;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@Service
@RequiredArgsConstructor
public class WritePhrasalVerbsToFile {

    /* ── настройки ─────────────────────────────────────────── */
    private static final int    MAX_PV = 30;                 // макс. фраз-глаголов в строке
    private static final char   DELIM  = '#';
    private static final String[] HEADER = buildHeader();

    /*──────────────────────────────────────────────────────────*/
    @Transactional(readOnly = true)
    public void writePVsToFile(CambWordEntity word, String filePath) throws IOException {

        /* 0.  у слова вообще нет фразовых глаголов — ничего не пишем */
        if (word.getPhrasalVerbs() == null || word.getPhrasalVerbs().isEmpty()) return;

        Path path = Paths.get(filePath);

        /* 1. создаём файл + header, если ещё не существует */
        if (Files.notExists(path)) {
            Files.createDirectories(path.getParent());
            try (CSVWriter w = newWriter(path, StandardOpenOption.CREATE)) {
                w.writeNext(HEADER);
            }
        }

        /* 2. порядковый номер (строка без учёта header) */
        long num = Files.lines(path).count();   // header идёт как строка 0

        /* 3. формируем строку */
        String[] row = new String[2 + MAX_PV];
        row[0] = String.valueOf(num);
        row[1] = word.getWord();

        int col = 0;
        for (PhrasalVerb pv : word.getPhrasalVerbs()) {
            if (col >= MAX_PV) break;
            row[2 + col] = pv.getPhrasalVerb();
            col++;
        }

        /* 4. пишем (append) */
        try (CSVWriter w = newWriter(path, StandardOpenOption.APPEND)) {
            w.writeNext(row);
        }
    }

    /* ── helpers ──────────────────────────────────────────────*/
    private static CSVWriter newWriter(Path p, StandardOpenOption opt) throws IOException {
        return new CSVWriter(
                Files.newBufferedWriter(p, opt, StandardOpenOption.WRITE),
                DELIM,
                CSVWriter.NO_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                CSVWriter.DEFAULT_LINE_END);
    }

    private static String[] buildHeader() {
        String[] h = new String[2 + MAX_PV];
        h[0] = "num";
        h[1] = "word_text";
        for (int i = 0; i < MAX_PV; i++) h[2 + i] = "pv" + (i + 1);
        return h;
    }
}


