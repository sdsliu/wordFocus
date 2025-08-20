package com.word_focus.demo.entity.cambrige;


import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "camb_examples")
public class CambExample {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sense_id", length = 32, nullable = false)
    private String senseId;

    @ManyToOne
    @JoinColumn(name = "word_id", nullable = false)
    private CambWordEntity word;

    @ManyToOne
    @JoinColumn(name = "definition_id")
    private CambDefinition definition;

    @Column(nullable = false)
    private String example;
}
