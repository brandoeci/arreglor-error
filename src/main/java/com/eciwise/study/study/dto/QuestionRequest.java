package com.eciwise.study.study.dto;

import com.eciwise.study.study.QuestionType;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request base para crear o editar una pregunta.
 * Jackson usa el campo "type" para deserializar al subtipo correcto.
 *
 * Ejemplos de JSON:
 *
 * TRUE_FALSE:
 * { "type": "TRUE_FALSE", "questionText": "¿La luna es un satelite?", "correctValue": true }
 *
 * OPEN:
 * { "type": "OPEN", "questionText": "Explica la fotosintesis",
 *   "correctAnswer": "Proceso por el cual...", "hint": "Piensa en clorofila" }
 *
 * CLOSED:
 * { "type": "CLOSED", "questionText": "Capital de Colombia",
 *   "correctAnswer": "Bogota", "options": ["Medellin", "Bogota", "Cali"] }
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = TrueFalseQuestionRequest.class, name = "TRUE_FALSE"),
        @JsonSubTypes.Type(value = OpenQuestionRequest.class,      name = "OPEN"),
        @JsonSubTypes.Type(value = ClosedQuestionRequest.class,    name = "CLOSED")
})
public abstract class QuestionRequest {

    @NotNull
    public abstract QuestionType getType();

    @NotBlank
    public abstract String getQuestionText();
}
