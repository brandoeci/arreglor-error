package com.eciwise.study.study.dto;

import com.eciwise.study.study.QuestionType;

import java.time.Instant;
import java.util.List;

/**
 * Respuesta unificada para cualquier tipo de pregunta.
 * Los campos especificos de cada tipo son null cuando no aplican:
 *
 * TRUE_FALSE : correctValue presente, hint y options son null
 * OPEN       : hint puede estar presente, correctValue y options son null
 * CLOSED     : options presente, correctValue y hint son null
 */
public record QuestionResponse(
        Long id,
        Long collectionId,
        QuestionType type,
        String questionText,
        String correctAnswer,

        // TRUE_FALSE
        Boolean correctValue,

        // OPEN
        String hint,

        // CLOSED
        List<String> options,

        Instant createdAt
) {}
