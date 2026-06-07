package com.eciwise.study.study.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request para enviar la respuesta a una pregunta de la sesion.
 *
 * Para flashcards: answer = "true" si la sabia, "false" si no.
 * Para T/F:        answer = "true" o "false".
 * Para cerradas:   answer = texto exacto de la opcion elegida.
 * Para abiertas:   answer = respuesta en texto libre.
 *
 * Ejemplo:
 * {
 *   "sessionQuestionId": 87,
 *   "answer": "true"
 * }
 */
public record AnswerRequest(
        @NotNull Long sessionQuestionId,
        @NotBlank String answer
) {}
