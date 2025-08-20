package com.word_focus.demo.mappers;

import com.word_focus.demo.dto.DefinitionDto;
import com.word_focus.demo.dto.ExampleDto;
import com.word_focus.demo.dto.MeaningWithTranslationDto;
import com.word_focus.demo.dto.TranslationDto;
import com.word_focus.demo.dto.WordMeaningDto;
import com.word_focus.demo.entity.ExampleEntity;
import com.word_focus.demo.entity.MeaningEntity;
import com.word_focus.demo.entity.WordDefinitionEntity;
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
public class WordDefinitionMapperImpl implements WordDefinitionMapper {

    @Override
    public WordMeaningDto fromEntityToMeaningDto(WordDefinitionEntity wordDefinitionEntity) {
        if ( wordDefinitionEntity == null ) {
            return null;
        }

        WordMeaningDto wordMeaningDto = new WordMeaningDto();

        wordMeaningDto.setTranslation( wordDefinitionEntityToTranslationDto( wordDefinitionEntity ) );
        wordMeaningDto.setDefinition( wordDefinitionEntityToDefinitionDto( wordDefinitionEntity ) );
        wordMeaningDto.setId( wordDefinitionEntity.getSkyEngId() );
        wordMeaningDto.setWordId( wordDefinitionEntity.getWordId() );
        wordMeaningDto.setDifficultyLevel( wordDefinitionEntity.getDifficultyLevel() );
        wordMeaningDto.setPartOfSpeechCode( wordDefinitionEntity.getPartOfSpeechCode() );
        wordMeaningDto.setPrefix( wordDefinitionEntity.getPrefix() );
        wordMeaningDto.setText( wordDefinitionEntity.getText() );
        wordMeaningDto.setSoundUrl( wordDefinitionEntity.getSoundUrl() );
        wordMeaningDto.setTranscription( wordDefinitionEntity.getTranscription() );
        wordMeaningDto.setMnemonics( wordDefinitionEntity.getMnemonics() );

        wordMeaningDto.setUpdatedAt( wordDefinitionEntity.getUpdatedAt() != null ? wordDefinitionEntity.getUpdatedAt().toString() : null );
        wordMeaningDto.setExamples( mapExamples(wordDefinitionEntity.getExamples()) );
        wordMeaningDto.setMeaningsWithSimilarTranslation( mapMeanings(wordDefinitionEntity.getMeanings()) );

        return wordMeaningDto;
    }

    @Override
    public List<ExampleDto> mapExamples(List<ExampleEntity> examples) {
        if ( examples == null ) {
            return null;
        }

        List<ExampleDto> list = new ArrayList<ExampleDto>( examples.size() );
        for ( ExampleEntity exampleEntity : examples ) {
            list.add( mapExampleEntityToDto( exampleEntity ) );
        }

        return list;
    }

    @Override
    public List<MeaningWithTranslationDto> mapMeanings(List<MeaningEntity> meanings) {
        if ( meanings == null ) {
            return null;
        }

        List<MeaningWithTranslationDto> list = new ArrayList<MeaningWithTranslationDto>( meanings.size() );
        for ( MeaningEntity meaningEntity : meanings ) {
            list.add( mapMeaningEntityToDto( meaningEntity ) );
        }

        return list;
    }

    @Override
    public MeaningWithTranslationDto mapMeaningEntityToDto(MeaningEntity meaningEntity) {
        if ( meaningEntity == null ) {
            return null;
        }

        MeaningWithTranslationDto meaningWithTranslationDto = new MeaningWithTranslationDto();

        meaningWithTranslationDto.setTranslation( meaningEntityToTranslationDto( meaningEntity ) );
        if ( meaningEntity.getMeaningId() != null ) {
            meaningWithTranslationDto.setMeaningId( meaningEntity.getMeaningId().intValue() );
        }
        meaningWithTranslationDto.setFrequencyPercent( meaningEntity.getFrequencyPercent() );
        meaningWithTranslationDto.setPartOfSpeechAbbreviation( meaningEntity.getPartOfSpeechAbbreviation() );

        return meaningWithTranslationDto;
    }

    @Override
    public ExampleDto mapExampleEntityToDto(ExampleEntity exampleEntity) {
        if ( exampleEntity == null ) {
            return null;
        }

        ExampleDto exampleDto = new ExampleDto();

        exampleDto.setText( exampleEntity.getExampleText() );
        exampleDto.setSoundUrl( exampleEntity.getExampleSoundUrl() );

        return exampleDto;
    }

    protected TranslationDto wordDefinitionEntityToTranslationDto(WordDefinitionEntity wordDefinitionEntity) {
        if ( wordDefinitionEntity == null ) {
            return null;
        }

        TranslationDto translationDto = new TranslationDto();

        translationDto.setText( wordDefinitionEntity.getTranslationText() );
        translationDto.setNote( wordDefinitionEntity.getTranslationNote() );

        return translationDto;
    }

    protected DefinitionDto wordDefinitionEntityToDefinitionDto(WordDefinitionEntity wordDefinitionEntity) {
        if ( wordDefinitionEntity == null ) {
            return null;
        }

        DefinitionDto definitionDto = new DefinitionDto();

        definitionDto.setText( wordDefinitionEntity.getDefinitionText() );
        definitionDto.setSoundUrl( wordDefinitionEntity.getDefinitionSoundUrl() );

        return definitionDto;
    }

    protected TranslationDto meaningEntityToTranslationDto(MeaningEntity meaningEntity) {
        if ( meaningEntity == null ) {
            return null;
        }

        TranslationDto translationDto = new TranslationDto();

        translationDto.setText( meaningEntity.getTranslationText() );
        translationDto.setNote( meaningEntity.getTranslationNote() );

        return translationDto;
    }
}
