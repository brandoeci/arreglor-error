package com.eciwise.study.study.dto;

import com.eciwise.study.study.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Request para crear o editar una pregunta cerrada (seleccion multiple).
 *
 * Reglas:
 *  - Minimo 2 opciones, maximo 5.
 *  - correctAnswer debe estar entre las opciones (validado en QuestionService).
 *
 * Ejemplo:
 * {
 *   "type": "CLOSED",
 *   "questionText": "¿Cual es la capital de Colombia?",
 *   "correctAnswer": "Bogota",
 *   "options": ["Medellin", "Bogota", "Cali", "Barranquilla"]
 * }
 */
@Getter
@Setter
@NoArgsConstructor
public class ClosedQuestionRequest extends QuestionRequest {

    @NotBlank
    private String questionText;

    @NotBlank
    private String correctAnswer;

    @NotNull
    @Size(min = 2, max = 5, message = "Debe tener entre 2 y 5 opciones")
    private List<@NotBlank String> options;

    @Override
    public QuestionType getType() {
        return QuestionType.CLOSED;
    }

    @Override
    public String getQuestionText() {
        return questionText;
    }
}
