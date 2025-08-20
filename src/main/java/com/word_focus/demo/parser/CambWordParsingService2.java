package com.word_focus.demo.parser;

import com.word_focus.demo.entity.cambrige.*;
import com.word_focus.demo.repository.cambrepository.CambWordRepository;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CambWordParsingService2 {

    private final CambWordRepository wordRepo;

    /* ───── внешний API ─────────────────────────────────────── */

    public boolean isWordExists(String w) { return wordRepo.existsByWordIgnoreCase(w); }

    @Transactional(readOnly = true)
    public List<String> filterUnknownLemmas(List<String> lemmas) {

        List<String> result = new ArrayList<>();
        Set<String>  seen   = new HashSet<>();

        for (String raw : lemmas) {
            if (raw == null) continue;

            String lemma = raw.trim();
            if (lemma.isEmpty()) continue;

            if (!seen.add(lemma.toLowerCase())) continue;   // убираем дубли

            // слово считаем «неизвестным», если
            //   ─ его вовсе нет в БД  ИЛИ
            //   ─ оно есть, но перевод пока пустой
            if (!wordRepo.existsIgnoreCase(lemma)) {
                result.add(lemma);                          // порядок сохраняем
            }
        }
        return result;
    }

    public List<String> getSuggestions(String word) throws IOException {

        try {
            // URL формата: https://dictionary.cambridge.org/search/english-russian/direct/?q=<word>
            Document doc = Jsoup.connect(
                    "https://dictionary.cambridge.org/search/english-russian/direct/?q=" +
                            URLEncoder.encode(word, StandardCharsets.UTF_8)
            ).get();

            List<String> suggestions = fetchOrderedSuggestions(doc);

            return suggestions.isEmpty()
                    ? null
                    : suggestions;

        } catch (IOException io) {
            throw new IOException("word" + word);
        }
    }


    /**
     * Извлекает «Search suggestions» со страницы Cambridge, сохраняя
     * порядок так, как он отображается в HTML-разметке.
     */
    public List<String> fetchOrderedSuggestions(Document doc) {

        List<String> suggestions = new ArrayList<>();

        /* 1. находим H1 со строкой "Search suggestions" --------------- */
        Element h1 = doc.selectFirst("h1:matchesOwn(^\\s*Search suggestions)");
        if (h1 == null) {
            return suggestions;                       // на странице нет блока подсказок
        }

        /* 2. ищем ближайший последующий <ul class="hul-u"> ------------- */
        Element ul = h1;
        do {
            ul = ul.nextElementSibling();
        } while (ul != null && !"ul".equals(ul.tagName()));
        if (ul == null) {
            return suggestions;                       // защита от неожиданной разметки
        }

        /* 3. извлекаем слова в том порядке, как они идут в <li> -------- */
        for (Element li : ul.select("> li")) {        // только прямые потомки
            Element a = li.selectFirst("a[href]");
            if (a != null) {
                String word = a.text().trim();
                if (!word.isEmpty()) {
                    suggestions.add(word);
                }
            }
        }
        return suggestions;
    }


    @Transactional
    public CambWordEntity parseWordPage(Document doc, String wordText) {

        long t = System.currentTimeMillis();
        CambWordEntity word = buildWordEntity(doc, wordText);
        System.out.printf("parse only     = %d ms%n", System.currentTimeMillis() - t);

        if (wordRepo.existsByWordIgnoreCase(word.getWord())) {
            System.out.printf("Слово «%s» уже существует%n", word.getWord());
        } else {
            t = System.currentTimeMillis();
            wordRepo.save(word);
            System.out.printf("save (batched) = %d ms%n", System.currentTimeMillis() - t);
        }
        return word;
    }

    /* ───── основная сборка сущности ───────────────────────── */

    public CambWordEntity buildWordEntity(Document doc, String wordText) {

        CambWordEntity word = new CambWordEntity();
        word.setWord(wordText);

        int ordinal = 0;                         // для fallback-senseId
        boolean verbFormsCaptured = false;
        CambDefinition minLevelDef = null;       // будем искать «самый низкий» уровень

        /* 1. каждое <div class="entry-body"> — отдельная запись Cambridge */
        for (Element entry : doc.select("div.entry-body")) {

            /* формы глагола читаем только один раз */
            if (!verbFormsCaptured) {
                word.setPresentParticiple(formOf(entry, "present participle"));
                word.setPastTense        (formOf(entry, "past tense"));
                word.setPastParticiple   (formOf(entry, "past participle"));
                verbFormsCaptured = true;
            }
            ordinal = parseSenses(entry, word, wordText, ordinal);

            /* запоминаем минимальный уровень */
            for (CambDefinition d : word.getDefinitions()) {
                if (minLevelDef == null ||
                        levelRank(d.getLevel()) < levelRank(minLevelDef.getLevel())) {
                    minLevelDef = d;
                }
            }

            addExtraExamples(entry, word);
        }

        /* 2. phrasal verbs / idioms по всему документу */
        long tPv = System.currentTimeMillis();
        parsePhrasalVerbs(doc, word);
        System.out.printf("phrasal-verbs  = %d ms%n", System.currentTimeMillis() - tPv);

        long tId = System.currentTimeMillis();
        parseIdioms(doc, word);
        System.out.printf("idioms         = %d ms%n", System.currentTimeMillis() - tId);

        /* 3. уровень и перевод — из минимального CEFR-sense */
        if (minLevelDef != null) {
            word.setLevel(cut(minLevelDef.getLevel(), 10));
            word.setTranslation(minLevelDef.getTranslation());
        }

        /* 4. обрезаем part_of_speech до 10 символов */
        word.setPartOfSpeech(cut(word.getPartOfSpeech(), 20));

        return word;
    }

    /* ───── обработка sense-ов одной entry-body ────────────── */

    private int parseSenses(Element entry,
                            CambWordEntity word,
                            String wordText,
                            int ordinalStart) {

        final String entryPos = cut(firstText(entry, ".pos-header .pos.dpos"), 20);
        int ordinal = ordinalStart;

        for (Element ds : entry.select(".pr.dsense")) {

            String pos = cut(firstText(ds, ".pos.dsense_pos,.pos.dpos"), 50);
            if (pos.isBlank()) pos = entryPos;

            String guide = cut(
                    ds.select(".guideword.dsense_gw").text()
                            .replaceAll("[()]", "").trim(), 50);

            for (Element defBlock : ds.select(".def-block.ddef_block")) {
                ordinal++;

                String senseId = defBlock.attr("data-wl-senseid").trim();
                if (senseId.isEmpty()) senseId = wordText + "#" + ordinal;

                CambDefinition def = new CambDefinition();
                def.setSenseId(senseId);
                def.setWord(word);
                def.setPartOfSpeech(pos);
                def.setShortDefinition(guide);
                def.setDefinition(firstText(defBlock, ".def.ddef_d", -1));
                def.setLevel      (cut(firstText(defBlock, ".epp-xref.dxref"), 10));
                def.setTranslation(cut(firstText(defBlock, ".trans.dtrans.dtrans-se"), 50));

                for (Element eg : defBlock.select(".dexamp .eg")) {
                    CambExample ex = new CambExample();
                    ex.setWord(word);
                    ex.setDefinition(def);
                    ex.setSenseId(senseId);
                    ex.setExample(eg.text().trim());
                    def.getExamples().add(ex);
                }
                word.getDefinitions().add(def);

                if (word.getPartOfSpeech() == null || word.getPartOfSpeech().isBlank())
                    word.setPartOfSpeech(pos);
            }
        }
        /* pure phrasal-verb pages */
        if (word.getDefinitions().isEmpty() && !entryPos.isBlank())
            word.setPartOfSpeech(entryPos);

        return ordinal;
    }

    /* ───── utilities ──────────────────────────────────────── */

    private static final Map<String,Integer> CEFR_MAP = Map.of(
            "a1", 1, "a2", 2, "b1", 3, "b2", 4, "c1", 5, "c2", 6
    );
    private int levelRank(String lvl) {
        if (lvl == null) return Integer.MAX_VALUE;
        return CEFR_MAP.getOrDefault(lvl.toLowerCase(), Integer.MAX_VALUE);
    }

    private String formOf(Element entry, String label) {
        Element lab = entry.selectFirst("span.dlab:matchesOwn(^" + label + "$)");
        if (lab != null) {
            Element val = lab.parent().selectFirst(".dinf");
            if (val != null) return val.text().trim();
        }
        return "";
    }

    private static String firstText(Element root, String css) {
        Element e = root.selectFirst(css);
        return e != null ? e.text().trim() : "";
    }
    private static String firstText(Element root, String css, int max) {
        return cut(firstText(root, css), max);
    }
    private static String cut(String s, int max) {
        return max > 0 && s != null && s.length() > max ? s.substring(0, max) : s;
    }

    /* ───── phrasal verbs ──────────────────────────────────── */
    private void parsePhrasalVerbs(Element root, CambWordEntity word) {
        final int MAX_LEN = 30;              // соответствует camb_phrasal_verbs.phrasal_verb

        Set<String> seen = new HashSet<>();
        for (Element el : root.select("div.xref.phrasal_verbs span.x-h.dx-h")) {

            String pv = el.text().trim();
            if (pv.isEmpty() || !seen.add(pv)) continue;

            /* ——— ГЛАВНОЕ ИЗМЕНЕНИЕ ——— */
            if (pv.length() > MAX_LEN) {          // обрезаем до допустимой длины
                pv = pv.substring(0, MAX_LEN);
            }

            PhrasalVerb v = new PhrasalVerb();
            v.setWord(word);
            v.setWordText(word.getWord());
            v.setPhrasalVerb(pv);
            word.getPhrasalVerbs().add(v);
        }
    }

    /* ───── idioms ─────────────────────────────────────────── */
    private void parseIdioms(Element root, CambWordEntity word) {

        Set<String> seen = new HashSet<>();

        for (Element sec : root.select("section")) {
            String header = sec.selectFirst("h2,h3,header") != null
                    ? sec.selectFirst("h2,h3,header").text().toLowerCase()
                    : "";
            if (header.contains("idiom")) {
                for (Element span : sec.select("span.phrase.haf, span.phrase-title")) {
                    addIdiom(span.text(), word, seen);
                }
            }
        }
        for (Element block : root.select("div.phrase-block.dphrase-block")) {
            Element title = block.selectFirst("span.phrase-title, span.phrase.haf");
            if (title != null) addIdiom(title.text(), word, seen);
        }
    }

    private void addIdiom(String raw, CambWordEntity word, Set<String> seen) {
        String txt = raw.trim();
        if (!txt.isEmpty() && seen.add(txt)) {
            Idiom idiom = new Idiom();
            idiom.setWord(word);
            idiom.setIdiom(txt);
            word.getIdioms().add(idiom);
        }
    }

    /* ───── extra examples ────────────────────────────────── */
    private void addExtraExamples(Element entry, CambWordEntity word) {

        Elements extra = entry.select(".lbb.lb-cm.lpt-10 .deg");
        if (extra.isEmpty()) {
            extra = entry.select("> span.deg, div:not(.def-block) span.deg");
        }

        CambDefinition firstDef = word.getDefinitions().stream()
                .findFirst().orElse(null);
        String firstSense = firstDef != null ? firstDef.getSenseId() : "";

        for (Element eg : extra) {
            String txt = eg.text().trim();
            if (txt.isEmpty()) continue;

            CambExample ex = new CambExample();
            ex.setWord(word);
            ex.setDefinition(firstDef);
            ex.setSenseId(firstSense);
            ex.setExample(txt);
            word.getWordExamples().add(ex);
        }
    }
}

