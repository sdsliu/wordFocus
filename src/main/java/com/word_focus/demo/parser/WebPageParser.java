package com.word_focus.demo.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class WebPageParser {

    public void parse(String url) {

        try {
            // Загружаем страницу
            Document doc = Jsoup.connect(url).get();

            // Ищем все элементы с классом "trans dtrans dtrans-se" и языком "ru" для перевода
            Elements translations = doc.select("span.trans.dtrans.dtrans-se[lang=ru]");
            for (Element translation : translations) {
                String translationText = translation.text();
                System.out.println("Translation: " + translationText);
            }

            // Ищем элементы с классом "pos dsense_pos" для извлечения части речи (например, "noun")
            Elements partsOfSpeech = doc.select("span.pos.dsense_pos");
            for (Element pos : partsOfSpeech) {
                String partOfSpeechText = pos.text();
                System.out.println("Part of Speech: " + partOfSpeechText);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
