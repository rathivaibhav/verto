package com.verto.quizapp.service;

import com.verto.quizapp.dto.AnswerSubmissionDto;
import com.verto.quizapp.dto.ScoreDto;
import com.verto.quizapp.entity.Option;
import com.verto.quizapp.entity.Question;
import com.verto.quizapp.entity.Quiz;
import com.verto.quizapp.repository.QuestionRepository;
import com.verto.quizapp.repository.QuizRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private QuizService quizService;

    @Test
    void calculateScore_shouldReturnCorrectScore() {
        // Arrange
        Quiz mockQuiz = new Quiz();
        mockQuiz.setId(1L);

        Question q1 = new Question();
        q1.setId(101L);
        Option q1_opt1 = new Option(); q1_opt1.setId(1L); q1_opt1.setCorrect(false);
        Option q1_opt2 = new Option(); q1_opt2.setId(2L); q1_opt2.setCorrect(true);
        q1.setOptions(Arrays.asList(q1_opt1, q1_opt2));

        Question q2 = new Question();
        q2.setId(102L);
        Option q2_opt1 = new Option(); q2_opt1.setId(3L); q2_opt1.setCorrect(true);
        Option q2_opt2 = new Option(); q2_opt2.setId(4L); q2_opt2.setCorrect(false);
        q2.setOptions(Arrays.asList(q2_opt1, q2_opt2));

        mockQuiz.setQuestions(Arrays.asList(q1, q2));

        AnswerSubmissionDto submission1 = new AnswerSubmissionDto();
        submission1.setQuestionId(101L);
        submission1.setSelectedOptionId(2L);

        AnswerSubmissionDto submission2 = new AnswerSubmissionDto();
        submission2.setQuestionId(102L);
        submission2.setSelectedOptionId(4L);

        List<AnswerSubmissionDto> submissions = Arrays.asList(submission1, submission2);

        when(quizRepository.findById(1L)).thenReturn(Optional.of(mockQuiz));
        when(questionRepository.findById(101L)).thenReturn(Optional.of(q1));
        when(questionRepository.findById(102L)).thenReturn(Optional.of(q2));

        ScoreDto result = quizService.calculateScore(1L, submissions);

        assertEquals(1, result.getScore());
        assertEquals(2, result.getTotal());
    }
}
