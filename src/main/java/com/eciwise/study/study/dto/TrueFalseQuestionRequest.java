package com.eciwise.study.study.dto;

import com.eciwise.study.study.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request para crear o editar una pregunta de verdadero o falso.
 *
 * Ejemplo:
 * {
 *   "type": "TRUE_FALSE",
 *   "questionText": "¿La fotosintesis ocurre en los cloroplastos?",
 *   "correctValue": true
 * }
 */
@Getter
@Setter
@NoArgsConstructor
public class TrueFalseQuestionRequest extends QuestionRequest {

    @NotBlank
    private String questionText;

    @NotNull
    private Boolean correctValue;

    @Override
    public QuestionType getType() {
        return QuestionType.TRUE_FALSE;
    }

    @Override
    public String getQuestionText() {
        return questionText;
    }
}
