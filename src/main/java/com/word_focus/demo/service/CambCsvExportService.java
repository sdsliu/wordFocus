package com.word_focus.demo.service;

import com.opencsv.CSVWriter;
import com.word_focus.demo.entity.cambrige.CambDefinition;
import com.word_focus.demo.entity.cambrige.CambExample;
import com.word_focus.demo.entity.cambrige.CambWordEntity;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


//@Service
//public class CambCsvExportService {
//
//    public void writeCambWordsToFile(List<CambWordEntity> words, String filePath) {
//        try {
//            File file = new File(filePath);
//            if (!file.exists()) file.createNewFile();
//
//            try (CSVWriter writer = new CSVWriter(new FileWriter(filePath, true),
//                    '#', CSVWriter.NO_QUOTE_CHARACTER,
//                    CSVWriter.DEFAULT_ESCAPE_CHARACTER,
//                    CSVWriter.DEFAULT_LINE_END)) {
//
//                if (file.length() == 0) {
//                    String[] header = prepareHeader();
//                    writer.writeNext(header);
//                }
//
//                for (CambWordEntity word : words) {
//                    writer.writeNext(prepareCsvRecord(word));
//                }
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    private String[] prepareHeader() {
//        List<String> header = new ArrayList<>(List.of(
//                "id", "word", "part_of_speech", "present_participle", "past_tense", "past_participle"
//        ));
//
//        for (int i = 1; i <= 5; i++) {
//            header.add("definition" + i + "_id");
//            header.add("short_definition" + i);
//            header.add("definition" + i);
//            header.add("level" + i);
//        }
//
//        for (int i = 1; i <= 5; i++) {
//            header.add("example" + i);
//        }
//
//        for (int i = 1; i <= 5; i++) {
//            header.add("phrasal_verb" + i);
//        }
//
//        for (int i = 1; i <= 5; i++) {
//            header.add("idiom" + i);
//        }
//
//        return header.toArray(new String[0]);
//    }
//
//    private String[] prepareCsvRecord(CambWordEntity word) {
//        List<String> values = new ArrayList<>(List.of(
//                String.valueOf(word.getId()),
//                word.getWord(),
//                word.getPartOfSpeech(),
//                word.getPresentParticiple(),
//                word.getPastTense(),
//                word.getPastParticiple()
//        ));
//
//        List<CambDefinition> defs = word.getDefinitions();
//        for (int i = 0; i < 5; i++) {
//            if (i < defs.size()) {
//                CambDefinition def = defs.get(i);
//                values.add(String.valueOf(def.getId()));
//                values.add(def.getShortDefinition());
//                values.add(def.getDefinition());
//                values.add(def.getLevel());
//            } else {
//                values.add(""); values.add(""); values.add(""); values.add("");
//            }
//        }
//
//        List<CambExample> exs = word.getWordExamples();
//        for (int i = 0; i < 5; i++) {
//            values.add(i < exs.size() ? exs.get(i).getExample() : "");
//        }
//
//        List<CambPhrasalVerbEntity> pv = word.getPhrasalVerbs();
//        for (int i = 0; i < 5; i++) {
//            values.add(i < pv.size() ? pv.get(i).getPhrasalVerb() : "");
//        }
//
//        List<CambIdiomEntity> idioms = word.getIdioms();
//        for (int i = 0; i < 5; i++) {
//            values.add(i < idioms.size() ? idioms.get(i).getIdiom() : "");
//        }
//
//        return values.toArray(new String[0]);
//    }
//}
