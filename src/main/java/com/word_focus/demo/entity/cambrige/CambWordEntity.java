package com.word_focus.demo.entity.cambrige;


import jakarta.persistence.*;


import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;


import java.util.ArrayList;
import java.util.List;

@Data
@ToString(exclude = {
        "definitions",
        "phrasalVerbs",
        "idioms",
        "wordExamples"
})
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "camb_words")
public class CambWordEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String word;

    private String level;
    private String translation;
    private String otherDefTranslations;

    private String partOfSpeech;
    private String presentParticiple;
    private String pastTense;
    private String pastParticiple;

    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CambDefinition> definitions = new ArrayList<>();

    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PhrasalVerb> phrasalVerbs = new ArrayList<>();

    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Idiom> idioms = new ArrayList<>();

    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CambExample> wordExamples = new ArrayList<>();
}


