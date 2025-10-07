package com.verto.quizapp.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;
@Data
public class QuestionDto {
    @NotBlank(message = "Question text cannot be blank")
    @Size(max = 300, message = "Question text must be less than 300 characters")
    private String text;

    @NotNull
    @Size(min = 2, message = "A question must have at least 2 options")
    private List<OptionDto> options;
}