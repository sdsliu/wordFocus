package com.word_focus.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

//сделать название в единственном числе
@Entity
@Table(name = "examples")
@Getter
@Setter
public class ExampleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "word_id", nullable = false)
    private WordDefinitionEntity word;  // Исправлено на WordDefinitionEntity

    @Column(name = "example_text", nullable = false)
    private String exampleText;

    @Column(name = "example_sound_url")
    private String exampleSoundUrl;
}