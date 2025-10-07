package com.verto.quizapp.controller;

import com.verto.quizapp.dto.*;
import com.verto.quizapp.entity.Question;
import com.verto.quizapp.entity.Quiz;
import com.verto.quizapp.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @PostMapping
    public ResponseEntity<Quiz> createQuiz(@Valid @RequestBody QuizDto quizDto) {
        Quiz createdQuiz = quizService.createQuiz(quizDto);
        return new ResponseEntity<>(createdQuiz, HttpStatus.CREATED);
    }

    @PostMapping("/{quizId}/questions")
    public ResponseEntity<Question> addQuestionToQuiz(@PathVariable Long quizId, @Valid @RequestBody QuestionDto questionDto) {
        Question newQuestion = quizService.addQuestionToQuiz(quizId, questionDto);
        return new ResponseEntity<>(newQuestion, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Quiz>> getAllQuizzes() {
        return ResponseEntity.ok(quizService.getAllQuizzes());
    }
    @GetMapping("/{quizId}/questions")
    public ResponseEntity<List<QuestionDto>> getQuestionsForQuiz(@PathVariable Long quizId) {
        List<QuestionDto> questions = quizService.getQuestionsForQuiz(quizId);
        return ResponseEntity.ok(questions);
    }

    @PostMapping("/{quizId}/submit")
    public ResponseEntity<ScoreDto> submitQuiz(@PathVariable Long quizId, @RequestBody List<AnswerSubmissionDto> submissions) {
        ScoreDto score = quizService.calculateScore(quizId, submissions);
        return ResponseEntity.ok(score);
    }
}