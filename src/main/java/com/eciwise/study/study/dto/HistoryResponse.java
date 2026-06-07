package com.eciwise.study.study.dto;

import com.eciwise.study.study.SessionMode;
import com.eciwise.study.study.subject.dto.SubjectResponse;

import java.time.Instant;

/**
 * Entrada del historial de sesiones completadas.
 */
public record HistoryResponse(
        Long sessionId,
        SessionMode mode,
        SubjectResponse subject,
        int corte,
        Integer totalQuestions,
        Double score,
        String feedback,
        Instant completedAt
) {}