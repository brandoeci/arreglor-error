package com.eciwise.study.study.dto;

import com.eciwise.study.study.QuestionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request para iniciar una sesion en modo REPASO.
 *
 * questionType puede ser:
 *   "TRUE_FALSE" -> solo preguntas V/F
 *   "OPEN"       -> solo preguntas abiertas
 *   "CLOSED"     -> solo preguntas cerradas
 *   "FLASHCARD"  -> solo flashcards
 *   null         -> TODAS (mezcla todos los tipos)
 *
 * Ejemplo:
 * {
 *   "subjectId": 3,
 *   "corte": 1,
 *   "questionType": "TRUE_FALSE"
 * }
 */
public record RepasoSessionRequest(
        @NotNull Long subjectId,
        @NotNull @Min(1) Integer corte,
        QuestionType questionType
) {}
