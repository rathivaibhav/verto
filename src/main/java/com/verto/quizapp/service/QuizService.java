package com.verto.quizapp.service;

import com.verto.quizapp.dto.*;
import com.verto.quizapp.entity.*;
import com.verto.quizapp.exception.ResourceNotFoundException;
import com.verto.quizapp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;

    @Transactional
    public Quiz createQuiz(QuizDto quizDto) {
        Quiz quiz = new Quiz();
        quiz.setTitle(quizDto.getTitle());
        return quizRepository.save(quiz);
    }

    @Transactional
    public Question addQuestionToQuiz(Long quizId, QuestionDto questionDto) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + quizId));

        Question question = new Question();
        question.setText(questionDto.getText());
        question.setQuiz(quiz);

        List<Option> options = new ArrayList<>();
        for (OptionDto optionDto : questionDto.getOptions()) {
            Option option = new Option();
            option.setText(optionDto.getText());
            option.setCorrect(optionDto.isCorrect());
            option.setQuestion(question);
            options.add(option);
        }
        question.setOptions(options);

        return questionRepository.save(question);
    }

    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    // This DTO mapping logic ensures the 'isCorrect' field is not sent to the client
    public List<QuestionDto> getQuestionsForQuiz(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + quizId));

        return quiz.getQuestions().stream()
                .map(this::convertQuestionToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ScoreDto calculateScore(Long quizId, List<AnswerSubmissionDto> submissions) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + quizId));

        int score = 0;
        for (AnswerSubmissionDto submission : submissions) {
            Question question = questionRepository.findById(submission.getQuestionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found with id: " + submission.getQuestionId()));

            // Find the correct option ID for the question
            Long correctOptionId = question.getOptions().stream()
                    .filter(Option::isCorrect)
                    .findFirst()
                    .map(Option::getId)
                    .orElseThrow(() -> new IllegalStateException("Question has no correct answer: " + question.getId()));

            if (correctOptionId.equals(submission.getSelectedOptionId())) {
                score++;
            }
        }
        return new ScoreDto(score, quiz.getQuestions().size());
    }

    // Helper to convert Question Entity to DTO (hiding correct answer)
    private QuestionDto convertQuestionToDto(Question question) {
        QuestionDto questionDto = new QuestionDto();
        questionDto.setText(question.getText()); // In a real app, you'd add ID here too

        List<OptionDto> optionDtos = question.getOptions().stream().map(option -> {
            OptionDto optionDto = new OptionDto();
            optionDto.setText(option.getText()); // And ID here
            optionDto.setCorrect(false); // **IMPORTANT: Always set to false for client**
            return optionDto;
        }).collect(Collectors.toList());

        questionDto.setOptions(optionDtos);
        return questionDto;
    }
}