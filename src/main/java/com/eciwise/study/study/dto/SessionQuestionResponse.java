package com.eciwise.study.study.dto;

import com.eciwise.study.study.QuestionType;

import java.util.List;

/**
 * Pregunta dentro de una sesion.
 *
 * La respuesta correcta (correctAnswer) solo se incluye
 * si el estudiante ya respondio la pregunta.
 * Antes de responder, correctAnswer es null.
 */
public record SessionQuestionResponse(
        Long sessionQuestionId,
        int orderIndex,
        QuestionType type,
        String questionText,

        // Solo CLOSED
        List<String> options,

        // Solo OPEN
        String hint,

        // Resultado (null si aun no respondio)
        String userAnswer,
        Boolean correct,

        // Solo visible despues de responder
        String correctAnswer
) {}
