package com.word_focus.demo.service;

import com.opencsv.CSVWriter;
import com.word_focus.demo.entity.ExampleEntity;
import com.word_focus.demo.entity.MeaningEntity;
import com.word_focus.demo.entity.WordDefinitionEntity;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.List;

@Service
public class CsvExportService {

    public void writeWordDefinToFile(List<WordDefinitionEntity> entities, String filePath) {
        try {
            File file = new File(filePath);

            if (!file.exists()) {
                file.createNewFile();
            }


            try (CSVWriter writer = new CSVWriter(new FileWriter(filePath, true),
                    '#',
                    CSVWriter.NO_QUOTE_CHARACTER,
                    CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                    CSVWriter.DEFAULT_LINE_END)) {


                if (file.length() == 0) {
                    String[] header = {
                            "id", "wordId", "partOfSpeechCode",
                            "prefix",
                            "text", "transcription", "mnemonics", "translation_text", "translation_note",
                            "definition_text", "definition_soundUrl",
                            // Meaning-related fields for 8 meanings
                            "meaningId1", "frequencyPercent1", "partOfSpeechAbbreviation1", "meaning_translation_text1", "meaning_translation_note1",
                            "meaningId2", "frequencyPercent2", "partOfSpeechAbbreviation2", "meaning_translation_text2", "meaning_translation_note2",
                            "meaningId3", "frequencyPercent3", "partOfSpeechAbbreviation3", "meaning_translation_text3", "meaning_translation_note3",
                            "meaningId4", "frequencyPercent4", "partOfSpeechAbbreviation4", "meaning_translation_text4", "meaning_translation_note4",
                            "meaningId5", "frequencyPercent5", "partOfSpeechAbbreviation5", "meaning_translation_text5", "meaning_translation_note5",
                            "meaningId6", "frequencyPercent6", "partOfSpeechAbbreviation6", "meaning_translation_text6", "meaning_translation_note6",
                            "meaningId7", "frequencyPercent7", "partOfSpeechAbbreviation7", "meaning_translation_text7", "meaning_translation_note7",
                            "meaningId8", "frequencyPercent8", "partOfSpeechAbbreviation8", "meaning_translation_text8", "meaning_translation_note8",
                            // Example-related fields for 6 examples
                            "example1_text", "example1_soundUrl", "example2_text", "example2_soundUrl", "example3_text", "example3_soundUrl",
                            "example4_text", "example4_soundUrl", "example5_text", "example5_soundUrl", "example6_text", "example6_soundUrl"
                    };
                    writer.writeNext(header);
                }

                // Запись данных
                for (WordDefinitionEntity word : entities) {
                    String[] csvRecord = prepareCsvRecord(word);
                    writer.writeNext(csvRecord);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String[] prepareCsvRecord(WordDefinitionEntity word) {
        String[] meaningValues = prepareMeaningFields(word.getMeanings());
        String[] exampleValues = prepareExampleFields(word.getExamples());

        // Create the full CSV record with core fields, meaning values, and example values
        return new String[]{
                String.valueOf(word.getSkyEngId()),
                word.getWordId() != null ? word.getWordId().toString() : "",
                word.getPartOfSpeechCode(),
                word.getPrefix(),
                word.getText(),
                word.getTranscription(),
                word.getMnemonics(),
                word.getTranslationText(),
                word.getTranslationNote(),
                word.getDefinitionText(),
                word.getDefinitionSoundUrl(),
                // Append meaning-related fields (max 8 meanings)
                meaningValues[0], meaningValues[1], meaningValues[2], meaningValues[3], meaningValues[4],
                meaningValues[5], meaningValues[6], meaningValues[7], meaningValues[8], meaningValues[9],
                meaningValues[10], meaningValues[11], meaningValues[12], meaningValues[13], meaningValues[14],
                meaningValues[15], meaningValues[16], meaningValues[17], meaningValues[18], meaningValues[19],
                meaningValues[20], meaningValues[21], meaningValues[22], meaningValues[23], meaningValues[24],
                meaningValues[25], meaningValues[26], meaningValues[27], meaningValues[28], meaningValues[29],
                meaningValues[30], meaningValues[31], meaningValues[32], meaningValues[33], meaningValues[34],
                meaningValues[35], meaningValues[36], meaningValues[37], meaningValues[38], meaningValues[39],
                // Append example-related fields (max 6 examples)
                exampleValues[0], exampleValues[1], exampleValues[2], exampleValues[3],
                exampleValues[4], exampleValues[5], exampleValues[6], exampleValues[7],
                exampleValues[8], exampleValues[9], exampleValues[10], exampleValues[11]
        };
    }

    // Prepare meaning-related fields (up to 8 meanings, 5 fields per meaning)
    private String[] prepareMeaningFields(List<MeaningEntity> meanings) {
        String[] meaningValues = new String[40]; // 8 meanings, 5 fields each

        if(meanings != null && !meanings.isEmpty()) {
            for (int i = 0; i < meanings.size() && i < 8; i++) {
                MeaningEntity meaning = meanings.get(i);
                int index = i * 5; // 5 fields per meaning
                meaningValues[index] = String.valueOf(meaning.getMeaningId());
                meaningValues[index + 1] = meaning.getFrequencyPercent() != null ? meaning.getFrequencyPercent() : "";
                meaningValues[index + 2] = meaning.getPartOfSpeechAbbreviation();
                meaningValues[index + 3] = meaning.getTranslationText();
                meaningValues[index + 4] = meaning.getTranslationNote();
            }
        }
        return meaningValues;
    }

    // Prepare example-related fields (up to 6 examples, 2 fields per example)
    private String[] prepareExampleFields(List<ExampleEntity> examples) {
        String[] exampleValues = new String[12]; // 6 examples, 2 fields each
        if(examples != null && !examples.isEmpty()) {
            for (int i = 0; i < examples.size() && i < 6; i++) {
                ExampleEntity example = examples.get(i);
                int index = i * 2; // 2 fields per example
                exampleValues[index] = example.getExampleText();
                exampleValues[index + 1] = example.getExampleSoundUrl();
            }
        }
        return exampleValues;
    }

    public int getLastProcessedId(String filePath) {
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            // Если файл не существует или пуст, начнем с первого ID
            return 180001;
        }

        String lastLine = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                lastLine = currentLine;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return 1;  // В случае ошибки начинаем с первого ID
        }

        if (lastLine != null && !lastLine.isEmpty()) {
            String[] values = lastLine.split("#");
            try {
                // Предположим, что ID находится в первом столбце CSV
                return Integer.parseInt(values[0]) + 1;  // Возвращаем следующий ID после последнего
            } catch (NumberFormatException e) {
                e.printStackTrace();
                return 1;  // В случае ошибки возвращаем 1
            }
        }

        return 1;  // Если файл пуст или нет валидной последней строки
    }
}