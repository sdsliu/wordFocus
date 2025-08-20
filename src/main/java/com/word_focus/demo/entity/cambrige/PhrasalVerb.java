package com.word_focus.demo.entity.cambrige;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "camb_phrasal_verbs")
public class PhrasalVerb {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "word_id", nullable = false)
    private CambWordEntity word;

    @Column(name = "word_text", length = 30, nullable = false)
    private String wordText;

    @Column(nullable = false)
    private String phrasalVerb;
}

