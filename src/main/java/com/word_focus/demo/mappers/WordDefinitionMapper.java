package com.word_focus.demo.mappers;

import com.word_focus.demo.dto.ExampleDto;
import com.word_focus.demo.dto.MeaningWithTranslationDto;
import com.word_focus.demo.dto.WordMeaningDto;
import com.word_focus.demo.entity.ExampleEntity;
import com.word_focus.demo.entity.MeaningEntity;
import com.word_focus.demo.entity.WordDefinitionEntity;
import org.mapstruct.*;
import java.util.List;

@Mapper(componentModel = "spring")
public interface WordDefinitionMapper {

    @Mapping(target = "id", source = "skyEngId")
    @Mapping(target = "wordId", source = "wordId")
    @Mapping(target = "difficultyLevel", source = "difficultyLevel")
    @Mapping(target = "partOfSpeechCode", source = "partOfSpeechCode")
    @Mapping(target = "prefix", source = "prefix")
    @Mapping(target = "text", source = "text")
    @Mapping(target = "soundUrl", source = "soundUrl")
    @Mapping(target = "transcription", source = "transcription")
    @Mapping(target = "mnemonics", source = "mnemonics")
    @Mapping(target = "updatedAt", expression = "java(wordDefinitionEntity.getUpdatedAt() != null ? wordDefinitionEntity.getUpdatedAt().toString() : null)")

    @Mapping(target = "translation.text", source = "translationText")
    @Mapping(target = "translation.note", source = "translationNote")
    @Mapping(target = "definition.text", source = "definitionText")
    @Mapping(target = "definition.soundUrl", source = "definitionSoundUrl")

    // Используем метод mapExamples для маппинга коллекции примеров
    @Mapping(target = "examples", expression = "java(mapExamples(wordDefinitionEntity.getExamples()))")

    // Используем метод mapMeanings для маппинга коллекции значений
    @Mapping(target = "meaningsWithSimilarTranslation", expression = "java(mapMeanings(wordDefinitionEntity.getMeanings()))")
    WordMeaningDto fromEntityToMeaningDto(WordDefinitionEntity wordDefinitionEntity);

    List<ExampleDto> mapExamples(List<ExampleEntity> examples);

    List<MeaningWithTranslationDto> mapMeanings(List<MeaningEntity> meanings);

    // Маппинг одного значения
    @Mapping(target = "translation.text", source = "translationText")
    @Mapping(target = "translation.note", source = "translationNote")
    MeaningWithTranslationDto mapMeaningEntityToDto(MeaningEntity meaningEntity);

    // Маппинг одного примера
    @Mapping(target = "text", source = "exampleText")
    @Mapping(target = "soundUrl", source = "exampleSoundUrl")
    ExampleDto mapExampleEntityToDto(ExampleEntity exampleEntity);


}


