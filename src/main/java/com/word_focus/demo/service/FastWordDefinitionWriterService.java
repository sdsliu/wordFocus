package com.word_focus.demo.service;

import com.word_focus.demo.client.SkyEngDictionaryMeaningsIdFeignClient;
import com.word_focus.demo.dto.WordMeaningDto;
import com.word_focus.demo.entity.WordDefinitionEntity;
import com.word_focus.demo.mappers.DtoToEntityDefinitionMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class FastWordDefinitionWriterService {

    private final SkyEngDictionaryMeaningsIdFeignClient meaningsClient;
    private final CsvExportService csvExportService;
    private final DtoToEntityDefinitionMapper dtoToEntityDefinitionMapper;

    public FastWordDefinitionWriterService(SkyEngDictionaryMeaningsIdFeignClient meaningsClient,
                                 CsvExportService csvExportService,
                                 DtoToEntityDefinitionMapper dtoToEntityDefinitionMapper) {
        this.meaningsClient = meaningsClient;
        this.csvExportService = csvExportService;
        this.dtoToEntityDefinitionMapper = dtoToEntityDefinitionMapper;
    }

    public void fetchAndSaveMeaningsParallel(int endId) {
        String pathFile = "path_to_your_file.csv";
        int startId = csvExportService.getLastProcessedId(pathFile);
//        int endId = 267000;
        int batchSize = 100;  // Number of entities per batch
        int parallelism = 10; // Number of parallel threads

        ExecutorService executor = Executors.newFixedThreadPool(parallelism);
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        List<WordDefinitionEntity> buffer = Collections.synchronizedList(new ArrayList<>());

        for (int i = startId; i <= endId; i++) {
            final int currentId = i;

            CompletableFuture<Void> future = CompletableFuture.supplyAsync(() -> {
                try {
                    // Fetch meanings from the API
                    List<WordMeaningDto> meanings = meaningsClient.getMeaningsByIds(currentId);

                    // Convert DTO to entity and add to buffer
                    if (!meanings.isEmpty()) {
                        WordMeaningDto meaning = meanings.get(0); // Assuming you need only the first
                        WordDefinitionEntity entity = dtoToEntityDefinitionMapper.dtoToEntity(meaning);
                        synchronized (buffer) {
                            buffer.add(entity);
                            if (buffer.size() >= batchSize) {
                                // Write buffer to file and clear it
                                csvExportService.writeWordDefinToFile(new ArrayList<>(buffer), pathFile);
                                buffer.clear();
                            }
                        }
                    }
                } catch (Exception e) {
                    // Handle exception
                    System.err.println("Error processing ID " + currentId + ": " + e.getMessage());
                }
                return null;
            }, executor);

            futures.add(future);
        }

        // Wait for all futures to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        // Write any remaining entities in the buffer
        if (!buffer.isEmpty()) {
            csvExportService.writeWordDefinToFile(new ArrayList<>(buffer), pathFile);
        }

        // Shutdown the executor service
        executor.shutdown();
    }
}
