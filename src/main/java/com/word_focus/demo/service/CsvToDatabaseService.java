package com.word_focus.demo.service;

import com.word_focus.demo.entity.ExampleEntity;
import com.word_focus.demo.entity.MeaningEntity;
import com.word_focus.demo.entity.WordDefinitionEntity;
import com.word_focus.demo.repository.ExampleRepository;
import com.word_focus.demo.repository.MeaningRepository;
import com.word_focus.demo.repository.WordDefinitionRepository;
import org.hibernate.annotations.BatchSize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvToDatabaseService {

    @Autowired
    private WordDefinitionRepository wordDefinitionRepository;
    @Autowired
    private MeaningRepository meaningRepository;
    @Autowired
    private ExampleRepository exampleRepository;

    private static final int BATCH_SIZE = 100;  // Количество строк, которые будут считываться и сохраняться за один раз

    /**
     * Метод для постраничного чтения CSV-файла и сохранения данных в базу данных
     *
     * @param filePath путь к CSV файлу
     */
//    @BatchSize(size = 1000)
    //TODO
    public void saveWordsFromCsv(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new RuntimeException("Файл не найден: " + filePath);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            List<WordDefinitionEntity> wordBatch = new ArrayList<>();
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                // Пропускаем первую строку (заголовок)
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                System.out.println("Обрабатываем строку " + lineNumber + ": " + line);

                // Парсим строку CSV
                String[] values = line.split("#");
                if (values.length < 10) {
                    // Пропускаем строки, в которых недостаточно данных
                    System.err.println("Строка " + lineNumber + " пропущена: недостаточно данных.");
                    continue;
                }

                try {
                    // Создаем WordDefinitionEntity
                    WordDefinitionEntity wordEntity = new WordDefinitionEntity();
                    wordEntity.setSkyEngId(values[0]);
                    wordEntity.setWordId(Integer.parseInt(values[1]));
                    wordEntity.setPartOfSpeechCode(values[2]);
                    wordEntity.setPrefix(values[3]);
                    wordEntity.setText(values[4]);
                    wordEntity.setTranscription(values[5]);
                    wordEntity.setMnemonics(values[6]);
                    wordEntity.setTranslationText(values[7]);
                    wordEntity.setTranslationNote(values[8].isEmpty() ? null : values[7]);
                    wordEntity.setDefinitionText(values[9]);
                    wordEntity.setDefinitionSoundUrl(values[10]);

                    // Логируем основную информацию о слове
                    System.out.println("Создано слово: " + wordEntity.getText());

                    // Парсим и добавляем значения для MeaningEntity (максимум 8 значений)
                    List<MeaningEntity> meanings = new ArrayList<>();
                    for (int i = 11; i < values.length; i += 5) {
                        if (i + 4 < values.length) {
                            try {
                                MeaningEntity meaning = new MeaningEntity();
                                meaning.setMeaningId(Long.parseLong(values[i]));
                                meaning.setFrequencyPercent(values[i + 1]);
                                meaning.setPartOfSpeechAbbreviation(values[i + 2]);
                                meaning.setTranslationText(values[i + 3]);
                                meaning.setTranslationNote(values[i + 4]);
                                meaning.setWord(wordEntity);
                                meanings.add(meaning);
                            } catch (NumberFormatException e) {
                                // Логируем строку и значение, которое вызвало ошибку
                                System.err.println("Ошибка в формате значения в строке " + lineNumber + ": " + values[i] + ". Пропускаем значение.");
                            }
                        }
                    }

                    wordEntity.setMeanings(meanings);

                    // Парсим и добавляем примеры (если они есть)
                    List<ExampleEntity> examples = new ArrayList<>();
                    for (int i = 51; i < values.length && i + 1 < values.length; i += 2) {
                        ExampleEntity example = new ExampleEntity();
                        example.setExampleText(values[i]);
                        example.setExampleSoundUrl(values[i + 1]);
                        example.setWord(wordEntity);
                        examples.add(example);
                    }
                    wordEntity.setExamples(examples);

                    // Добавляем сущность в batch
                    wordBatch.add(wordEntity);

                } catch (Exception e) {
                    System.err.println("Ошибка при обработке строки " + lineNumber + ": " + e.getMessage());
                }

                // Если batch достиг заданного размера, сохраняем в базу и очищаем batch
                if (wordBatch.size() >= BATCH_SIZE) {
                    saveBatchToDatabase(wordBatch);
                    wordBatch.clear();
                    System.out.println("Записано " + BATCH_SIZE + " слов");
                }
            }

            // Сохраняем оставшиеся записи
            if (!wordBatch.isEmpty()) {
                saveBatchToDatabase(wordBatch);
            }

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Ошибка при чтении файла: " + filePath);
        }
    }

    /**
     * Метод для сохранения батча записей в базу данных
     *
     * @param wordBatch список слов, которые нужно сохранить
     */
    @Transactional
    public void saveBatchToDatabase(List<WordDefinitionEntity> wordBatch) {
        for (WordDefinitionEntity wordEntity : wordBatch) {
            // Сохраняем сущность слова
            wordDefinitionRepository.save(wordEntity);

            // Сохраняем связанные примеры и значения
            meaningRepository.saveAll(wordEntity.getMeanings());
            exampleRepository.saveAll(wordEntity.getExamples());
        }
    }
}

