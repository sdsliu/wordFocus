package com.word_focus.demo.service;

import com.word_focus.demo.client.SkyEngDictionaryFeignClient;
import com.word_focus.demo.entity.WordEntity;
import com.word_focus.demo.mappers.WordMapper;
import com.word_focus.demo.models.Meaning;
import com.word_focus.demo.models.Word;
import com.word_focus.demo.repository.WordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class WordSearchService {

    private final SkyEngDictionaryFeignClient dictionaryFeignClient;
    private final WordRepository wordRepository;
    private final WordMapper wordMapper;

    @Autowired
    public WordSearchService(SkyEngDictionaryFeignClient dictionaryFeignClient, WordRepository wordRepository, WordMapper wordMapper) {
        this.dictionaryFeignClient = dictionaryFeignClient;
        this.wordRepository = wordRepository;
        this.wordMapper = wordMapper;
    }

    public List<WordEntity> getAllWords() {
        return wordRepository.findAll();
    }

    public WordEntity getWordTranslation(String searchWord) {

        List<WordEntity> wordEntities = wordRepository.findByText(searchWord.toLowerCase());

        List<WordEntity> newWordEntities = new ArrayList<>();
        if (!wordEntities.isEmpty()) {
            return wordEntities.get(0);
        } else {
            List<Word> wordList = dictionaryFeignClient.getWordTranslation(searchWord);
            if (wordList != null && !wordList.isEmpty()) {
                for (Word word : wordList) {
                    for (Meaning meaning : word.getMeanings()) {
                        WordEntity wordEntity = new WordEntity();
                        wordEntity.setText(word.getText().toLowerCase());
                        wordEntity.setTranslation(meaning.getTranslation().getText());
                        wordEntity.setTranscription(meaning.getTranscription());
                        wordEntity.setPartOfSpeechCode(meaning.getPartOfSpeechCode());
                        wordEntity.setImageUrl(meaning.getImageUrl());
                        wordEntity.setSoundUrl(meaning.getSoundUrl());

                        wordRepository.save(wordEntity);
                        newWordEntities.add(wordEntity);
                    }
                }

                // Запись слов в файл
                writeWordsToFile(newWordEntities, "skyEngWords.csv");
            }
            return newWordEntities.get(0);
        }
    }


    public List<WordEntity> getAllMeanings(String searchWord) {

        List<WordEntity> wordEntities = wordRepository.findByText(searchWord.toLowerCase());

        List<WordEntity> newWordEntities = new ArrayList<>();
        if (!wordEntities.isEmpty()) {
            return wordEntities;
        } else {
            List<Word> wordList = dictionaryFeignClient.getWordTranslation(searchWord);
            if (wordList != null && !wordList.isEmpty()) {

                for (Word word : wordList) {
                    for (Meaning meaning : word.getMeanings()) {
                        WordEntity wordEntity = new WordEntity();
                        wordEntity.setText(word.getText().toLowerCase());
                        wordEntity.setTranslation(meaning.getTranslation().getText());
                        wordEntity.setTranscription(meaning.getTranscription());
                        wordEntity.setPartOfSpeechCode(meaning.getPartOfSpeechCode());
                        wordEntity.setImageUrl(meaning.getImageUrl());
                        wordEntity.setSoundUrl(meaning.getSoundUrl());

                        wordRepository.save(wordEntity);
                        newWordEntities.add(wordEntity);
                    }
                }
            }
            return newWordEntities;
        }
    }

    public static void writeWordsToFile(List<WordEntity> wordEntities, String filePath) {
        try (FileWriter writer = new FileWriter(filePath, true)) {
            for (WordEntity wordEntity : wordEntities) {
                String line = String.format("%s,%s,%s,%s,%s,%s,%s,%s\n",
                        wordEntity.getText(),
                        wordEntity.getTranslation(),
                        wordEntity.getNote(),
                        wordEntity.getTranscription(),
                        wordEntity.getPartOfSpeechCode(),
                        wordEntity.getWordLevel(),
                        wordEntity.getImageUrl(),
                        wordEntity.getSoundUrl()
                );
                writer.append(line);
            }
            System.out.println("Данные успешно записаны в файл.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}

