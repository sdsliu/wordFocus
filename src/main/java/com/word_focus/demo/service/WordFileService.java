package com.word_focus.demo.service;

import com.word_focus.demo.dto.ImportResultDto;
import com.word_focus.demo.entity.WordEntity;
import com.word_focus.demo.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class WordFileService implements CommandLineRunner {

    @Autowired
    private WordRepository wordRepository;

    @Override
    public void run(String... args){

        String filePath = "skyEngWords.csv";

        File file = new File(filePath);
        if (file.exists() && !file.isDirectory()) {
            importWordsFromFile(filePath);
        } else {
            System.err.println("The file " + filePath + " does not exist.");
        }
    }

    @Transactional
    public ImportResultDto importWordsFromFile(String filePath) {
        Set<String> uniqueWordCombinations = new HashSet<>();
        List<WordEntity> wordEntities = new ArrayList<>();
        // Счётчик вставленных записей
        int insertedRecordsCount = 0;
        long startTime = System.currentTimeMillis();  // Время начала операции

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split("#");
                if (values.length == 8) {  // Количество полей в CSV
                    String wordText = values[0].toLowerCase();
                    String translation = values[1];

                    // Создаем уникальный ключ на основе text и translation
                    String wordKey = wordText + ":" + translation;

                    // Проверяем, есть ли уже такая комбинация text и translation в Set
                    if (!uniqueWordCombinations.contains(wordKey)) {
                        WordEntity wordEntity = new WordEntity();
                        wordEntity.setText(wordText);
                        wordEntity.setTranslation(translation);
                        wordEntity.setNote(values[2]);
                        wordEntity.setTranscription(values[3]);
                        wordEntity.setPartOfSpeechCode(values[4]);
                        wordEntity.setWordLevel(values[5]);
                        wordEntity.setImageUrl(values[6]);
                        wordEntity.setSoundUrl(values[7]);

                        wordEntities.add(wordEntity);
                        uniqueWordCombinations.add(wordKey);  // Добавляем комбинацию в Set
                    }
                } else {
                    System.err.println("Неправильный формат строки: " + line);  // Отладочное сообщение
                }
            }

            if (!wordEntities.isEmpty()) {
                System.out.println("Записей для вставки: " + wordEntities.size());  // Диагностика
                wordRepository.saveAll(wordEntities);
                insertedRecordsCount = wordEntities.size();  // Счётчик вставленных записей
            } else {
                System.err.println("Файл не содержит корректных записей.");  // Диагностика
            }

        } catch (FileNotFoundException e) {
            System.err.println("Ошибка: файл не найден по пути: " + filePath);
            throw new RuntimeException("Файл не найден: " + filePath, e);
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + filePath);
            e.printStackTrace();
            throw new RuntimeException("Ошибка при чтении файла: " + filePath, e);
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.println("Количество вставленных записей: " + insertedRecordsCount);
        System.out.println("Время выполнения операции: " + duration + " мс");

        return new ImportResultDto(insertedRecordsCount, duration);
    }
}