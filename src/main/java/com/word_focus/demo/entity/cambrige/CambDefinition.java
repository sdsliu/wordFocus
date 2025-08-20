package com.word_focus.demo.entity.cambrige;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "camb_definitions")
public class CambDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sense_id", length = 32, nullable = false)
    private String senseId;

    @ManyToOne
    @JoinColumn(name = "word_id", nullable = false)
    private CambWordEntity word;

    @Column
    private String shortDefinition;

    @Column(nullable = false, columnDefinition = "text")
    private String definition;

    private String level;
    private String partOfSpeech;
    private String translation;

    @OneToMany(mappedBy = "definition",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<CambExample> examples = new ArrayList<>();

    @Override
    public String toString() {
        return "CambWordEntity{id=" + id + ", word='" + word + "'}";
    }
}

