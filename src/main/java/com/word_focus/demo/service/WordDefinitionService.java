package com.word_focus.demo.service;

import com.word_focus.demo.client.SkyEngDictionaryMeaningsIdFeignClient;
import com.word_focus.demo.dto.WordMeaningDto;
import com.word_focus.demo.entity.ExampleEntity;
import com.word_focus.demo.entity.MeaningEntity;
import com.word_focus.demo.entity.WordDefinitionEntity;
import com.word_focus.demo.mappers.DtoToEntityDefinitionMapper;
import com.word_focus.demo.mappers.WordDefinitionMapper;
import com.word_focus.demo.repository.ExampleRepository;
import com.word_focus.demo.repository.MeaningRepository;
import com.word_focus.demo.repository.WordDefinitionRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WordDefinitionService {

    private final SkyEngDictionaryMeaningsIdFeignClient meaningsClient;

    private final WordDefinitionRepository wordDefinitionRepository;

    private final ExampleRepository exampleRepository;

    private final MeaningRepository meaningRepository;

    private final CsvExportService csvExportService;

    private final WordDefinitionMapper wordDefinitionMapper;

    private final DtoToEntityDefinitionMapper dtoToEntityDefinitionMapper;

    public WordDefinitionService(SkyEngDictionaryMeaningsIdFeignClient meaningsClient, CsvExportService csvExportService, MeaningRepository meaningRepository, ExampleRepository exampleRepository, WordDefinitionRepository wordDefinitionRepository, WordDefinitionMapper wordDefinitionMapper, DtoToEntityDefinitionMapper dtoToEntityDefinitionMapper) {
        this.csvExportService = csvExportService;
        this.meaningRepository = meaningRepository;
        this.exampleRepository = exampleRepository;
        this.meaningsClient = meaningsClient;
        this.wordDefinitionRepository = wordDefinitionRepository;
        this.wordDefinitionMapper = wordDefinitionMapper;
        this.dtoToEntityDefinitionMapper = dtoToEntityDefinitionMapper;
    }

    @Transactional
    public WordDefinitionEntity saveWord(WordDefinitionEntity wordDefinitionEntity) {
        return wordDefinitionRepository.save(wordDefinitionEntity);
    }


    /**
     * Получение слова по skyEngId и его преобразование в WordMeaningDto.
     *
     * @param skyEngId уникальный идентификатор слова в SkyEng
     * @return WordMeaningDto объект, представляющий слово и его значения
     */
    public WordMeaningDto getWordBySkyEngId(String skyEngId) {
        WordDefinitionEntity wordDefinitionEntity = wordDefinitionRepository.findBySkyEngId(skyEngId);
        if (wordDefinitionEntity != null) {
            var dto = wordDefinitionMapper.fromEntityToMeaningDto(wordDefinitionEntity);
            return dto;
        }
        return null;
    }

    public WordMeaningDto getWordByText(String text) {
        return wordDefinitionRepository.findFirstByText(text)
                .map(wordDefinitionMapper::fromEntityToMeaningDto)
                .orElse(null);
    }

    public List<WordMeaningDto> getWordListByText(String text) {
        List<WordDefinitionEntity> wordEntities = wordDefinitionRepository.findAllByText(text);
        return wordEntities.stream()
                .map(wordDefinitionMapper::fromEntityToMeaningDto)
                .collect(Collectors.toList());
    }

    public WordDefinitionEntity getWordById(Long id) {
        return wordDefinitionRepository.findById(id).orElse(null);
    }


    //TODO
    //сделать асинхронно через Шедулер @Asinc
//    @Async
    public void fetchAndSaveMeanings(String pathFile, Integer from, Integer to) {

        if (pathFile == null){
            pathFile = "/data/path_to_your_file.csv";
        }
        int i;
        if (from == null) {
            i = csvExportService.getLastProcessedId(pathFile);
        } else {
            i = from;
        }

        for (; i <= to; i++) {
            try {
                // Получаем данные через feign meaningsClient
                List<WordMeaningDto> meanings = meaningsClient.getMeaningsByIds(i);

                WordMeaningDto meaning;

                if (!meanings.isEmpty()) {
                    meaning = meanings.get(0);
                    Thread.sleep(50);
                } else {
                    Thread.sleep(50);
                    continue;
                }

                System.out.println("id запроса = " + i + " id dto = " + meaning.getId());

                try {
                    var entity = dtoToEntityDefinitionMapper.dtoToEntity(meaning);
                    csvExportService.writeWordDefinToFile(List.of(entity), pathFile);
                } catch (Exception e) {
                    // Обработка ошибки при запросе meaningsClient
                    System.err.println("Ошибка при сохранении слова с id: " + i + ". Причина: " + e.getMessage());
                    e.printStackTrace();
                }
            } catch (Exception e) {
                // Обработка ошибки при запросе meaningsClient
                System.err.println("Ошибка при получении данных для id: " + i + ". Причина: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }


    @Transactional
    public WordDefinitionEntity saveMeaningToDatabase(WordMeaningDto wordMeaningDto) {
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
        WordDefinitionEntity savedWordDefinitionEntity = wordDefinitionRepository.save(wordDefinitionEntity);

        List<ExampleEntity> exampleEntities = new ArrayList<>();
        List<MeaningEntity> meaningEntities = new ArrayList<>();

        // Сохраняем примеры
        wordMeaningDto.getExamples().forEach(exampleDto -> {
            ExampleEntity exampleEntity = new ExampleEntity();
            exampleEntity.setWord(savedWordDefinitionEntity); // Устанавливаем родительский WordDefinitionEntity
            exampleEntity.setExampleText(exampleDto.getText());
            exampleEntity.setExampleSoundUrl(exampleDto.getSoundUrl());
            exampleRepository.save(exampleEntity);
            exampleEntities.add(exampleEntity);
        });

        // Сохраняем значения, только если translationText не является null
        wordMeaningDto.getMeaningsWithSimilarTranslation().forEach(meaning -> {
            if (meaning.getTranslation().getText() != null) {
                MeaningEntity meaningEntity = new MeaningEntity();
                meaningEntity.setWord(savedWordDefinitionEntity); // Устанавливаем родительский WordDefinitionEntity
                meaningEntity.setMeaningId((long) meaning.getMeaningId());
                meaningEntity.setFrequencyPercent(meaning.getFrequencyPercent());
                meaningEntity.setPartOfSpeechAbbreviation(meaning.getPartOfSpeechAbbreviation());
                meaningEntity.setTranslationText(meaning.getTranslation().getText());
                meaningEntity.setTranslationNote(meaning.getTranslation().getNote());
                meaningRepository.save(meaningEntity);
                meaningEntities.add(meaningEntity);
            } else {
                // Логируем, что translationText == null
                System.err.println("Пропущено значение с null translationText для meaningId: " + meaning.getMeaningId());
            }
        });

        // Устанавливаем сохраненные значения и примеры
        savedWordDefinitionEntity.setExamples(exampleEntities);
        savedWordDefinitionEntity.setMeanings(meaningEntities);

        return savedWordDefinitionEntity;
    }
}

