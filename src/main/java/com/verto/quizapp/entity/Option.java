package com.verto.quizapp.entity;

import com.verto.quizapp.entity.Question;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "question_option") // "option" is a reserved SQL keyword
public class Option {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String text;

    private boolean isCorrect;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    private Question question;
}