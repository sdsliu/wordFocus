package com.word_focus.demo.service;


import com.word_focus.demo.entity.ExampleEntity;
import com.word_focus.demo.entity.MeaningEntity;
import com.word_focus.demo.entity.WordDefinitionEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
class CsvBatchProcessor {

    @PersistenceContext
    private final EntityManager entityManager;

    public void processBatch(List<String> batchLines) {
        StopWatch watch = new StopWatch("Batch Processing");
        watch.start("Parse and Persist");

        int count = 0;
        for (String line : batchLines) {
            String[] values = line.split("#");

            if (values.length < 10) {
                System.err.println("Line skipped: insufficient data.");
                continue;
            }

            try {
                WordDefinitionEntity wordEntity = parseWordDefinition(values);
                wordEntity.setMeanings(parseMeanings(values, wordEntity));
                wordEntity.setExamples(parseExamples(values, wordEntity));

                entityManager.persist(wordEntity);

                count++;
                // Периодическая очистка контекста для снижения нагрузки на память:
                if (count % 50 == 0) {
                    entityManager.flush();
                    entityManager.clear();
                }
            } catch (Exception e) {
                System.err.println("Error processing line: " + e.getMessage());
            }
        }

        // Финальная очистка/сброс в конце батча
        entityManager.flush();
        entityManager.clear();

        watch.stop();
        System.out.println(watch.prettyPrint());
    }

    private WordDefinitionEntity parseWordDefinition(String[] values) {
        WordDefinitionEntity word = new WordDefinitionEntity();
        word.setSkyEngId(values[0]);
        word.setWordId(Integer.parseInt(values[1]));
        word.setPartOfSpeechCode(values[2]);
        word.setPrefix(values[3]);
        word.setText(values[4]);
        word.setTranscription(values[5]);
        word.setMnemonics(values[6]);
        word.setTranslationText(values[7]);
        word.setTranslationNote(values[8].isEmpty() ? null : values[8]);
        word.setDefinitionText(values[9]);
        word.setDefinitionSoundUrl(values[10]);
        return word;
    }

    private List<MeaningEntity> parseMeanings(String[] values, WordDefinitionEntity word) {
        List<MeaningEntity> meanings = new ArrayList<>();
        // Парсим блок значений (по 5 столбцов) с 11-го индекса до 50-го
        for (int i = 11; i + 4 < values.length && i < 51; i += 5) {
            try {
                MeaningEntity meaning = new MeaningEntity();
                meaning.setMeaningId(Long.parseLong(values[i]));
                meaning.setFrequencyPercent(values[i + 1]);
                meaning.setPartOfSpeechAbbreviation(values[i + 2]);
                meaning.setTranslationText(values[i + 3]);
                meaning.setTranslationNote(values[i + 4]);
                meaning.setWord(word);
                meanings.add(meaning);
            } catch (NumberFormatException e) {
                System.err.println("Invalid number at index " + i + ": " + values[i]);
            }
        }
        return meanings;
    }

    private List<ExampleEntity> parseExamples(String[] values, WordDefinitionEntity word) {
        List<ExampleEntity> examples = new ArrayList<>();
        // Парсим блок значений (по 2 столбца) с 51-го индекса до конца
        for (int i = 51; i + 1 < values.length; i += 2) {
            ExampleEntity example = new ExampleEntity();
            example.setExampleText(values[i]);
            example.setExampleSoundUrl(values[i + 1]);
            example.setWord(word);
            examples.add(example);
        }
        return examples;
    }
}
