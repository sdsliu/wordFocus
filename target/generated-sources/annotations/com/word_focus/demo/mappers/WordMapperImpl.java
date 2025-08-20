package com.word_focus.demo.mappers;

import com.word_focus.demo.dto.ResponseDto;
import com.word_focus.demo.entity.WordEntity;
import com.word_focus.demo.models.Word;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-16T13:41:27+0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.3 (Eclipse Adoptium)"
)
@Component
public class WordMapperImpl implements WordMapper {

    @Override
    public ResponseDto wordEntityToResponseDto(WordEntity wordEntity) {
        if ( wordEntity == null ) {
            return null;
        }

        ResponseDto responseDto = new ResponseDto();

        responseDto.setWord( wordEntity.getText() );
        responseDto.setTranslation( wordEntity.getTranslation() );
        responseDto.setTranscription( wordEntity.getTranscription() );
        responseDto.setPartOfSpeechCode( wordEntity.getPartOfSpeechCode() );
        responseDto.setImageUrl( wordEntity.getImageUrl() );
        responseDto.setSoundUrl( wordEntity.getSoundUrl() );

        return responseDto;
    }

    @Override
    public WordEntity wordToWordEntity(Word word) {
        if ( word == null ) {
            return null;
        }

        WordEntity wordEntity = new WordEntity();

        wordEntity.setText( word.getText() );
        wordEntity.setId( (long) word.getId() );

        fillFromMeanings( word, wordEntity );

        return wordEntity;
    }

    @Override
    public List<ResponseDto> wordEntitiesToResponseDtos(List<WordEntity> wordEntities) {
        if ( wordEntities == null ) {
            return null;
        }

        List<ResponseDto> list = new ArrayList<ResponseDto>( wordEntities.size() );
        for ( WordEntity wordEntity : wordEntities ) {
            list.add( wordEntityToResponseDto( wordEntity ) );
        }

        return list;
    }
}
