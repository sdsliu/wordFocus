package com.word_focus.demo.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class WiktionaryParserService {

    private static final String WIKTIONARY_URL = "https://ru.wiktionary.org/wiki/";

    public String getWordDefinition(String word) throws IOException {
        // Составляем URL для слова
        String url = WIKTIONARY_URL + word;

        // Загружаем HTML страницу
        Document doc = Jsoup.connect(url).get();

        // Извлекаем раздел с нужными данными
        Element definitionSection = doc.selectFirst("#Значение + ol"); // Используем CSS-селектор для выбора секции с значениями
        if (definitionSection != null) {
            // Извлекаем первое значение слова
            return definitionSection.text();
        } else {
            return "Определение не найдено.";
        }
    }
}
