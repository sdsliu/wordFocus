package com.word_focus.demo.service;

import com.word_focus.demo.entity.ExampleEntity;
import com.word_focus.demo.entity.MeaningEntity;
import com.word_focus.demo.entity.WordDefinitionEntity;
import com.word_focus.demo.repository.ExampleRepository;
import com.word_focus.demo.repository.MeaningRepository;
import com.word_focus.demo.repository.WordDefinitionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;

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

@Service
@RequiredArgsConstructor
public class CsvToDatabaseServiceV4 {


    private static final int BATCH_SIZE = 100;

    private final CsvBatchProcessor batchProcessor;

    public void saveWordsFromCsv(String filePath) {
        File file = new File(filePath);
        validateFileExists(file);

        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        List<Future<?>> futures = new ArrayList<>();
        StopWatch totalWatch = new StopWatch("CSV Import");

        try (BufferedReader reader = new BufferedReader(new FileReader(file), 128 * 1024)) {
            totalWatch.start("Read and Dispatch");
            List<String> lines = reader.lines().skip(1).collect(Collectors.toList());

            for (int i = 0; i < lines.size(); i += BATCH_SIZE) {
                int start = i;
                int end = Math.min(i + BATCH_SIZE, lines.size());
                List<String> batchLines = lines.subList(start, end);

                futures.add(executor.submit(() -> batchProcessor.processBatch(batchLines)));
            }
            totalWatch.stop();

            totalWatch.start("Await Threads");
            for (Future<?> future : futures) {
                future.get();
            }
            totalWatch.stop();

            System.out.println(totalWatch.prettyPrint());

        } catch (IOException | InterruptedException | ExecutionException e) {
            throw new RuntimeException("Error processing file: " + filePath, e);
        } finally {
            executor.shutdown();
        }
    }

    private void validateFileExists(File file) {
        if (!file.exists()) {
            throw new RuntimeException("File not found: " + file.getPath());
        }
    }
}

