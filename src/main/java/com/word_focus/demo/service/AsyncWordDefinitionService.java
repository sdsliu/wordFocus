package com.word_focus.demo.service;

import com.word_focus.demo.client.SkyEngDictionaryMeaningsIdFeignClient;
import com.word_focus.demo.dto.WordMeaningDto;
import com.word_focus.demo.entity.WordDefinitionEntity;
import com.word_focus.demo.mappers.DtoToEntityDefinitionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class AsyncWordDefinitionService {

    private final SkyEngDictionaryMeaningsIdFeignClient meaningsClient;
    private final CsvExportService csvExportService;
    private final DtoToEntityDefinitionMapper dtoToEntityDefinitionMapper;
    private final ReentrantLock fileLock = new ReentrantLock();
    private final Queue<WordDefinitionEntity> bufferQueue = new ConcurrentLinkedQueue<>();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public CompletableFuture<Void> fetchAndSaveMeaningsAsync(String pathFile, Integer from, Integer to) {
        final String finalPathFile = (pathFile == null) ? "/data/path_to_your_file_async.csv" : pathFile;
        int startId = (from == null) ? csvExportService.getLastProcessedId(finalPathFile) : from;

        List<CompletableFuture<Void>> futures = IntStream.rangeClosed(startId, to)
                .mapToObj(currentId -> CompletableFuture.runAsync(() -> processMeaning(currentId)))
                .toList();

        log.info("logs");

        CompletableFuture<Void> allOf = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));

        return allOf.thenRun(() -> {
            long startTime = System.currentTimeMillis();
            writeBufferToFileSequentially(finalPathFile);
            long endTime = System.currentTimeMillis();
            double durationInSeconds = (endTime - startTime) / 1000.0;
            System.out.println("Запись завершена, время на запись: " + durationInSeconds + " секунд");
        });
    }

    private void processMeaning(int currentId) {
        try {
            // Получаем данные через feign meaningsClient
            List<WordMeaningDto> meanings = meaningsClient.getMeaningsByIds(currentId);

            if (meanings.isEmpty()) {
                Thread.sleep(50);
                return;
            }

            WordMeaningDto meaning = meanings.get(0);
            Thread.sleep(50);

            System.out.println("id запроса = " + currentId + " id dto = " + meaning.getId());

            var entity = dtoToEntityDefinitionMapper.dtoToEntity(meaning);
            bufferQueue.add(entity);
        } catch (Exception e) {
            System.err.println("Ошибка при обработке слова с id: " + currentId + ". Причина: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void writeBufferToFileSequentially(String pathFile) {
        executorService.submit(() -> {
            fileLock.lock();
            try {
                int recordCount = 0;
                while (!bufferQueue.isEmpty()) {
                    WordDefinitionEntity entity = bufferQueue.poll();
                    if (entity != null) {
                        csvExportService.writeWordDefinToFile(List.of(entity), pathFile);
                        recordCount++;
                    }
                }
                System.out.println("Количество записей: " + recordCount);
            } finally {
                fileLock.unlock();
            }
        });
    }
}