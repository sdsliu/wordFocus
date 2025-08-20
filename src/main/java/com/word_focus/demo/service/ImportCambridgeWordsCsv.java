package com.word_focus.demo.service;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;
import com.word_focus.demo.entity.cambrige.CambDefinition;
import com.word_focus.demo.entity.cambrige.CambExample;
import com.word_focus.demo.entity.cambrige.CambWordEntity;

import com.word_focus.demo.repository.cambrepository.CambDefinitionRepository;
import com.word_focus.demo.repository.cambrepository.CambExampleRepository;
import com.word_focus.demo.repository.cambrepository.CambWordRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImportCambridgeWordsCsv {

    /* --------------- настройки CSV/БД ---------------- */
    private static final char DELIM = '#';

    private static final int COL_BASIC   = 8;   // word-поля до первого def
    private static final int DEF_FIELDS  = 8;   // senseId + dbId + 6
    private static final int MAX_DEF     = 22;  // столько же, сколько пишет Writer
    private static final int BATCH_SIZE  = 50;  // flush каждые 50 слов

    /* ограничения на длину строк в таблице */
    private static final int LEN_POS   = 10;
    private static final int LEN_LEVEL = 10;
    private static final int LEN_TRANSL= 50;
    private static final int LEN_SHORT = 32;

    /* -------------------------------------------------- */
    private final CambWordRepository wordRepo;
    private final EntityManager em;
    private final CambDefinitionRepository defRepo;
    private final CambExampleRepository exRepo;

    /* колонки в CSV:
       0 - id слова (camb_words.id   – *INTEGER*)
       1 - senseId                  – *VARCHAR(32)*
       2 - сам пример               – *TEXT*
    */
    private static final int COL_WORD_ID   = 0;
    private static final int COL_SENSE_ID  = 1;
    private static final int COL_EXAMPLE   = 2;

    private static final int LEN_SENSE_ID = 32;


    /* ======================================================================== */
    /* =======================  И М П О Р Т   П Р И М Е Р О В  ================ */
    /* ======================================================================== */

    /**
     * Формат строки примеров:<br/>
     * {@code num#word_text#senseId1#example1#senseId2#example2#...}
     */
    @Transactional
    public void importExamplesFile(Path csv) throws IOException {

        log.info("Импорт примеров из «{}» начат", csv.getFileName());

        long linesRead = 0;     // строк в файле, исключая header
        long inserted  = 0;     // реально вставленных примеров

        List<CambExample> batch = new ArrayList<>(BATCH_SIZE);

        try (CSVReader reader = new CSVReaderBuilder(Files.newBufferedReader(csv))
                .withCSVParser(new CSVParserBuilder().withSeparator(DELIM).build())
                .build()) {

            reader.readNext();                           // пропускаем заголовок
            String[] row;

            while ((row = reader.readNext()) != null) {
                linesRead++;

                /* ---- парсим word --------------------------------------------------- */
                if (row.length < 4) continue;           // 1‒senseId + 1‒example = минимум 4
                String wordText = row[1].trim();
                if (wordText.isEmpty()) continue;

                CambWordEntity word = wordRepo
                        .findFirstByWordIgnoreCase(wordText)
                        .orElse(null);
                if (word == null) continue;             // слова нет в БД ― пропускаем

                long wordId = word.getId();

                /* ---- перебираем пары senseId / example ---------------------------- */
                for (int i = 2; i + 1 < row.length; i += 2) {

                    String senseIdRaw = row[i].trim();
                    String exampleTxt = row[i + 1].trim();
                    if (senseIdRaw.isEmpty() && exampleTxt.isEmpty()) continue;

                    String senseId = cut(senseIdRaw, LEN_SENSE_ID);

                    /* формируем CambExample */
                    CambExample ex = new CambExample();
                    ex.setWord(word);
                    ex.setSenseId(senseId);
                    ex.setExample(exampleTxt);

                    /* пытаемся найти Definition, чтобы связать пример */
                    defRepo.findByWordIdAndSenseId(wordId, senseId)
                            .ifPresent(ex::setDefinition);

                    batch.add(ex);

                    /* batch-flush */
                    if (batch.size() >= BATCH_SIZE) {
                        persistExamples(batch);
                        inserted += batch.size();
                        batch.clear();
                    }
                }
            }

        } catch (CsvValidationException e) {
            throw new RuntimeException("Ошибка CSV-валидации: " + e.getMessage(), e);
        }

        /* хвост */
        if (!batch.isEmpty()) {
            persistExamples(batch);
            inserted += batch.size();
        }

        log.info("Примеры: обработано {} строк, добавлено {}", linesRead, inserted);
    }

    /* ---------- сохранение батча примеров ------------------------------------ */
    private void persistExamples(List<CambExample> batch) {
        exRepo.saveAll(batch);
        em.flush();
        em.clear();
    }

    /* -------------------------------------------------- */
    @Transactional
    public void importFile(Path csvPath) throws IOException {

        long linesTotal = 0, wordsImported = 0;
        List<CambWordEntity> batch = new ArrayList<>(BATCH_SIZE);

        try (CSVReader reader = new CSVReaderBuilder(
                Files.newBufferedReader(csvPath))
                .withCSVParser(new com.opencsv.CSVParserBuilder()
                        .withSeparator(DELIM).build())
                .build()) {

            String[] row;
            /* ---------- header ---------- */
            if ((row = reader.readNext()) == null) {
                log.warn("CSV пуст: {}", csvPath);
                return;
            }

            /* ---------- данные ---------- */
            while ((row = reader.readNext()) != null) {
                linesTotal++;

                /* уже есть такое слово?  → пропускаем */
                if (wordRepo.existsByWordIgnoreCase(row[1])) {
                    continue;                 // или замените на update-логику
                }

                CambWordEntity word = parseOneWord(row);
                batch.add(word);

                if (batch.size() >= BATCH_SIZE) {
                    persistBatch(batch);
                    wordsImported += batch.size();
                    batch.clear();
                }
            }
        } catch (CsvValidationException e) {
            throw new RuntimeException(e);
        }
        /* хвост */
        if (!batch.isEmpty()) {
            persistBatch(batch);
            wordsImported += batch.size();
        }
        log.info("Импорт завершён: строк {} / слов добавлено {} из {}",
                linesTotal, wordsImported, csvPath);
    }

    /* ---------- parse helpers ------------------------- */
    private CambWordEntity parseOneWord(String[] c) {

        CambWordEntity w = new CambWordEntity();

        /* базовые поля */
        w.setWord            (c[1]);
        w.setPartOfSpeech    (cut(c[2], LEN_POS));
        w.setLevel           (cut(c[3], LEN_LEVEL));
        w.setTranslation     (cut(c[4], LEN_TRANSL));
        w.setPresentParticiple(c[5]);
        w.setPastTense         (c[6]);
        w.setPastParticiple    (c[7]);

        /* определения */
        for (int i = 0; i < MAX_DEF; i++) {
            int base = COL_BASIC + i * DEF_FIELDS;
            if (base + 6 >= c.length) break;

            String senseId = c[base];
            String defText = c[base + 6];

            if (senseId.isBlank() && defText.isBlank()) continue;

            CambDefinition d = new CambDefinition();
            d.setSenseId        (senseId);
            d.setShortDefinition(cut(c[base + 2], LEN_SHORT));
            d.setPartOfSpeech   (cut(c[base + 3], LEN_POS));
            d.setLevel          (cut(c[base + 4], LEN_LEVEL));
            d.setTranslation    (cut(c[base + 5], LEN_TRANSL));
            d.setDefinition     (defText);
            d.setWord(w);

            w.getDefinitions().add(d);
        }
        return w;
    }

    private static String cut(String s, int max) {
        return s != null && s.length() > max ? s.substring(0, max) : s;
    }

    /* ---------- batch persist ------------------------- */
    private void persistBatch(List<CambWordEntity> batch) {
        wordRepo.saveAll(batch);
        em.flush();
        em.clear();
    }
}