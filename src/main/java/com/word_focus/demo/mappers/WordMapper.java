package com.word_focus.demo.mappers;

import com.word_focus.demo.dto.ResponseDto;
import com.word_focus.demo.entity.WordEntity;
import com.word_focus.demo.models.Meaning;
import com.word_focus.demo.models.Translation;
import com.word_focus.demo.models.Word;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WordMapper {
    @Mapping(source = "text", target = "word")
    ResponseDto wordEntityToResponseDto(WordEntity wordEntity);

    @Mapping(source = "text", target = "text")
    WordEntity wordToWordEntity(Word word);


    List<ResponseDto> wordEntitiesToResponseDtos(List<WordEntity> wordEntities);

    @AfterMapping
    default void fillFromMeanings(Word word, @MappingTarget WordEntity wordEntity) {
        if (word.getMeanings() != null && !word.getMeanings().isEmpty()) {
            Meaning meaning = word.getMeanings().get(0);
            if (meaning != null) {

                Translation translation = meaning.getTranslation();
                if (translation != null) {
                    wordEntity.setTranslation(translation.getText());
                    wordEntity.setNote(translation.getNote());
                }

                wordEntity.setTranscription(meaning.getTranscription());
                wordEntity.setPartOfSpeechCode(meaning.getPartOfSpeechCode());
                wordEntity.setImageUrl(meaning.getImageUrl());
                wordEntity.setSoundUrl(meaning.getSoundUrl());
            }
        }
    }
}
