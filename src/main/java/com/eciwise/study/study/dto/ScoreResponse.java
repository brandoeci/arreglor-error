package com.eciwise.study.study.dto;

/**
 * Score final al completar una sesion.
 */
public record ScoreResponse(
        Long sessionId,
        int totalQuestions,
        int correctAnswers,
        double score,
        String feedback
) {}
