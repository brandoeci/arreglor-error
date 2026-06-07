package com.eciwise.study.study.dto;

/**
 * Resultado inmediato tras enviar una respuesta.
 * Revela la respuesta correcta para retroalimentacion inmediata.
 */
public record AnswerResponse(
        Long sessionQuestionId,
        boolean correct,
        String correctAnswer,
        String feedback
) {}
