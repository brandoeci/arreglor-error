package com.eciwise.study.study.dto;

import com.eciwise.study.study.QuestionType;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request para crear o editar una pregunta abierta.
 *
 * Ejemplo:
 * {
 *   "type": "OPEN",
 *   "questionText": "Explica que es la fotosintesis",
 *   "correctAnswer": "Proceso por el cual las plantas convierten luz en energia",
 *   "hint": "Piensa en clorofila y CO2"
 * }
 */
@Getter
@Setter
@NoArgsConstructor
public class OpenQuestionRequest extends QuestionRequest {

    @NotBlank
    private String questionText;

    @NotBlank
    private String correctAnswer;

    /** Pista opcional que puede mostrarse al estudiante. */
    private String hint;

    @Override
    public QuestionType getType() {
        return QuestionType.OPEN;
    }

    @Override
    public String getQuestionText() {
        return questionText;
    }
}
