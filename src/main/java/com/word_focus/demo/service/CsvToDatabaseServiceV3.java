package com.word_focus.demo.service;

import com.word_focus.demo.entity.ExampleEntity;
import com.word_focus.demo.entity.MeaningEntity;
import com.word_focus.demo.entity.WordDefinitionEntity;
import com.word_focus.demo.repository.ExampleRepository;
import com.word_focus.demo.repository.MeaningRepository;
import com.word_focus.demo.repository.WordDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class CsvToDatabaseServiceV3 {

    private static final int BATCH_SIZE = 100;

    private final WordDefinitionRepository wordDefinitionRepository;
    private final MeaningRepository meaningRepository;
    private final ExampleRepository exampleRepository;

    public void saveWordsFromCsv(String filePath) {
        File file = new File(filePath);
        validateFileExists(file);

        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        List<Future<?>> futures = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file), 128 * 1024)) {
            List<String> lines = reader.lines().skip(1).collect(Collectors.toList());

            for (int i = 0; i < lines.size(); i += BATCH_SIZE) {
                int start = i;
                int end = Math.min(i + BATCH_SIZE, lines.size());
                List<String> batchLines = lines.subList(start, end);

                futures.add(executor.submit(() -> processBatch(batchLines)));
            }

            for (Future<?> future : futures) {
                future.get();
            }
        } catch (IOException | InterruptedException | ExecutionException e) {
            throw new RuntimeException("Error processing file: " + filePath, e);
        } finally {
            executor.shutdown();
        }
    }

    @Transactional
    public void processBatch(List<String> batchLines) {
        List<WordDefinitionEntity> wordBatch = new ArrayList<>();
        int lineNumber = 0;

        for (String line : batchLines) {
            lineNumber++;
            String[] values = line.split("#");

            if (values.length < 10) {
                System.err.println("Line skipped: insufficient data.");
                continue;
            }

            try {
                WordDefinitionEntity wordEntity = parseWordDefinition(values);
                wordEntity.setMeanings(parseMeanings(values, wordEntity));
                wordEntity.setExamples(parseExamples(values, wordEntity));

                wordBatch.add(wordEntity);
            } catch (Exception e) {
                System.err.println("Error processing line: " + e.getMessage());
            }
        }

        saveBatchToDatabase(wordBatch);
    }

    @Transactional
    public void saveBatchToDatabase(List<WordDefinitionEntity> wordBatch) {
        wordDefinitionRepository.saveAll(wordBatch);
        for (WordDefinitionEntity word : wordBatch) {
            meaningRepository.saveAll(word.getMeanings());
            exampleRepository.saveAll(word.getExamples());
        }
    }

    private void validateFileExists(File file) {
        if (!file.exists()) {
            throw new RuntimeException("File not found: " + file.getPath());
        }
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
