package com.word_focus.demo.parser;

import com.word_focus.demo.entity.cambrige.*;
import com.word_focus.demo.repository.cambrepository.*;
import lombok.RequiredArgsConstructor;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class CambWordParsingService {

    private final CambWordRepository wordRepository;

    @Transactional
    public CambWordEntity parseWordPage(Document document, String wordText) throws IOException {
        CambWordEntity word = buildWordEntity(document, wordText);
        saveWordEntity(word);
        return word;
    }

    public CambWordEntity buildWordEntity(Document document, String wordText) {
        String partOfSpeech = document.select(".pos.dpos").first().text();
        String presentParticiple = document.select(".inf-group:contains(present participle) .dinf").text();
        String pastTense = document.select(".inf-group:contains(past tense) .dinf").text();
        String pastParticiple = document.select(".inf-group:contains(past participle) .dinf").text();

        CambWordEntity word = new CambWordEntity();
        word.setWord(wordText);
        word.setPartOfSpeech(partOfSpeech);
        word.setPresentParticiple(presentParticiple);
        word.setPastTense(pastTense);
        word.setPastParticiple(pastParticiple);

        Elements definitions = document.select(".dsense");
        for (Element definitionElement : definitions) {
            String shortDefinition = definitionElement.select(".guideword").text().replaceAll("[()]", "");
            String level = definitionElement.select(".epp-xref.dxref").text();
            String definitionText = definitionElement.select(".def.ddef_d").text();
            String translation = definitionElement.select(".trans.dtrans.dtrans-se").text();

            // Создание объекта CambDefinition
            CambDefinition definition = new CambDefinition();
            definition.setWord(word);
            definition.setShortDefinition(shortDefinition);
            definition.setDefinition(definitionText);
            definition.setLevel(level);
            definition.setPartOfSpeech(partOfSpeech);
            definition.setTranslation(translation);

            word.getDefinitions().add(definition);

            Elements examples = definitionElement.select(".dexamp .eg");
            for (Element exampleElement : examples) {
                String exampleText = exampleElement.text();

                CambExample example = new CambExample();
                example.setDefinition(definition);
                example.setWord(word); // важно!
                example.setExample(exampleText);

                definition.getExamples().add(example);
            }
        }

        Elements phrasalVerbContainers = document.select("div.xref.phrasal_verbs");
        for (Element container : phrasalVerbContainers) {
            Elements phrasalVerbElements = container.select("span.x-h.dx-h");
            for (Element phrasalVerbElement : phrasalVerbElements) {
                String phrasalVerbText = phrasalVerbElement.text().trim();
                if (!phrasalVerbText.isEmpty()) {
                    PhrasalVerb phrasalVerb = new PhrasalVerb();
                    phrasalVerb.setPhrasalVerb(phrasalVerbText);
                    phrasalVerb.setWord(word);
                    word.getPhrasalVerbs().add(phrasalVerb);
                }
            }
        }

        Elements idiomSections = document.select("section:has(header:contains(Idioms and phrases))");
        for (Element section : idiomSections) {
            Elements idiomElements = section.select("ul.hax.hul-u li a span.phrase.haf");
            for (Element idiomElement : idiomElements) {
                String idiomText = idiomElement.text().trim();
                if (!idiomText.isEmpty()) {
                    Idiom idiom = new Idiom();
                    idiom.setIdiom(idiomText);
                    idiom.setWord(word);
                    word.getIdioms().add(idiom);
                }
            }
        }

        Elements wordExamplesElements = document.select(".lbb.lb-cm.lpt-10 .deg");

        CambDefinition firstDefinition = word.getDefinitions().isEmpty() ? null : word.getDefinitions().get(0);


        for (Element exampleElement : wordExamplesElements) {
            String exampleText = exampleElement.text();

            CambExample example = new CambExample();
            example.setDefinition(firstDefinition);  // если не принадлежит определению
            example.setExample(exampleText);
            example.setWord(word);

            word.getWordExamples().add(example);
        }

        word.setLevel(word.getDefinitions().get(0).getLevel());
        word.setTranslation(word.getDefinitions().get(0).getTranslation());

        return word;
    }

    @Transactional
    public void saveWordEntity(CambWordEntity word) {
        wordRepository.saveAndFlush(word);
    }
}



