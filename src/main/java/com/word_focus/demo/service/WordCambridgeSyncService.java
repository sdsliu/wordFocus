package com.word_focus.demo.service;

import com.word_focus.demo.entity.WordEntity;
import com.word_focus.demo.repository.WordRepository;
import com.word_focus.demo.repository.cambrepository.CambWordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 *  Служба-«мост»:  WordEntity  →  CambWordEntity.
 *
 *  – проверяет, сохранено ли слово в таблице camb_words;
 *  – при отсутствии запускает импорт CSV (v4-сервис);
 *  – после успешного импорта CambWordEntity появится в базе.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WordCambridgeSyncService {

    private final WordRepository         wordRepo;
    private final CambWordRepository cambRepo;
    private final CsvToDatabaseServiceV4 csvImportV4;

    /* каталог и префикс файлов – можно вынести в application.properties */
    private static final Path   CSV_DIR = Paths.get(".");           // корень проекта
    private static final String PREFIX  = "path_to_your_file";      // начало имени CSV
    private static final String EXT     = ".csv";

    /*--------------------------------------------------------------
      Синхронизация по ID WordEntity (вызывайте из контроллера)
    --------------------------------------------------------------*/
    @Transactional
    public void syncByWordId(long wordId) {

        WordEntity w = wordRepo.findById(wordId)
                .orElseThrow(() -> new IllegalArgumentException("Word id=" + wordId + " не найден"));

        if (cambRepo.existsByWordIgnoreCase(w.getText())) {
            log.info("Word «{}» уже в camb_words – пропускаю", w.getText());
            return;
        }

        Path csv = locateCsvFileForWord(w.getText());
        if (csv == null) {
            throw new RuntimeException("CSV-файл для слова «" + w.getText() + "» не найден");
        }

        log.info("Импортирую '{}' из {}", w.getText(), csv.getFileName());
        csvImportV4.saveWordsFromCsv(csv.toString());

        if (cambRepo.existsByWordIgnoreCase(w.getText())) {
            log.info("✓ Добавлено слово «{}» в camb_words", w.getText());
        } else {
            log.warn("После импорта слово «{}» всё ещё не найдено в camb_words", w.getText());
        }
    }

    /*--------------------------------------------------------------
      Простая эвристика поиска CSV:  PREFIX*.csv
    --------------------------------------------------------------*/
    private Path locateCsvFileForWord(String word) {
        try {
            return Files.list(CSV_DIR)
                    .filter(p -> p.getFileName().toString().startsWith(PREFIX)
                            && p.getFileName().toString().endsWith(EXT))
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            log.error("Сканирование каталога {} провалилось: {}", CSV_DIR, e.getMessage());
            return null;
        }
    }
}
