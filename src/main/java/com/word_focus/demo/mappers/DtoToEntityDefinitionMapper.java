package com.word_focus.demo.mappers;

import com.word_focus.demo.dto.WordMeaningDto;
import com.word_focus.demo.entity.ExampleEntity;
import com.word_focus.demo.entity.MeaningEntity;
import com.word_focus.demo.entity.WordDefinitionEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DtoToEntityDefinitionMapper {

    public WordDefinitionEntity dtoToEntity (WordMeaningDto wordMeaningDto) {
        // Create and save WordDefinitionEntity
        WordDefinitionEntity wordDefinitionEntity = new WordDefinitionEntity();
        wordDefinitionEntity.setSkyEngId(wordMeaningDto.getId());
        wordDefinitionEntity.setWordId(wordMeaningDto.getWordId());
        wordDefinitionEntity.setPartOfSpeechCode(wordMeaningDto.getPartOfSpeechCode());
        wordDefinitionEntity.setPrefix(wordMeaningDto.getPrefix());
        wordDefinitionEntity.setText(wordMeaningDto.getText());
        wordDefinitionEntity.setSoundUrl(wordMeaningDto.getSoundUrl());
        wordDefinitionEntity.setTranscription(wordMeaningDto.getTranscription());
        wordDefinitionEntity.setMnemonics(wordMeaningDto.getMnemonics());
        wordDefinitionEntity.setTranslationText(wordMeaningDto.getTranslation().getText());
        wordDefinitionEntity.setTranslationNote(wordMeaningDto.getTranslation().getNote());
        wordDefinitionEntity.setDefinitionText(wordMeaningDto.getDefinition().getText());
        wordDefinitionEntity.setDefinitionSoundUrl(wordMeaningDto.getDefinition().getSoundUrl());

        // Сохраняем WordDefinitionEntity, чтобы получить ID
//        WordDefinitionEntity savedWordDefinitionEntity = wordDefinitionRepository.save(wordDefinitionEntity);

        List<ExampleEntity> exampleEntities = new ArrayList<>();
        List<MeaningEntity> meaningEntities = new ArrayList<>();

        // Сохраняем примеры
        wordMeaningDto.getExamples().forEach(exampleDto -> {
            ExampleEntity exampleEntity = new ExampleEntity();
//            exampleEntity.setWord(savedWordDefinitionEntity); // Устанавливаем родительский WordDefinitionEntity
            exampleEntity.setExampleText(exampleDto.getText());
            exampleEntity.setExampleSoundUrl(exampleDto.getSoundUrl());
            exampleEntities.add(exampleEntity);
        });

        // Сохраняем значения, только если translationText не является null
        wordMeaningDto.getMeaningsWithSimilarTranslation().forEach(meaning -> {
            if (meaning.getTranslation().getText() != null) {
                MeaningEntity meaningEntity = new MeaningEntity();
//                meaningEntity.setWord(savedWordDefinitionEntity); // Устанавливаем родительский WordDefinitionEntity
                meaningEntity.setMeaningId((long) meaning.getMeaningId());
                meaningEntity.setFrequencyPercent(meaning.getFrequencyPercent());
                meaningEntity.setPartOfSpeechAbbreviation(meaning.getPartOfSpeechAbbreviation());
                meaningEntity.setTranslationText(meaning.getTranslation().getText());
                meaningEntity.setTranslationNote(meaning.getTranslation().getNote());
                meaningEntities.add(meaningEntity);
            } else {
                // Логируем, что translationText == null
                System.err.println("Пропущено значение с null translationText для meaningId: " + meaning.getMeaningId());
            }
        });

        // Устанавливаем сохраненные значения и примеры
        wordDefinitionEntity.setExamples(exampleEntities);
        wordDefinitionEntity.setMeanings(meaningEntities);

        return wordDefinitionEntity;
    }

}
