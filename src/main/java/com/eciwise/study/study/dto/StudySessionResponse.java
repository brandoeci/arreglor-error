package com.eciwise.study.study.dto;

import com.eciwise.study.study.QuestionType;
import com.eciwise.study.study.SessionMode;
import com.eciwise.study.study.SessionStatus;
import com.eciwise.study.study.subject.dto.SubjectResponse;

import java.time.Instant;
import java.util.List;

/**
 * Respuesta completa de una sesion de estudio con sus preguntas.
 */
public record StudySessionResponse(
        Long id,
        SessionMode mode,
        SessionStatus status,
        SubjectResponse subject,
        int corte,

        // Parcial
        java.time.LocalDate examDate,
        Double targetGrade,
        Integer questionCount,

        // Repaso
        QuestionType repasoType,

        // Score (disponible al completar)
        Double score,

        List<SessionQuestionResponse> questions,
        Instant createdAt
) {}