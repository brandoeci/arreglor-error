package com.eciwise.study.flashcard.dto;

import com.eciwise.study.flashcard.Visibility;
import com.eciwise.study.study.subject.dto.SubjectResponse;

import java.time.Instant;

public record CollectionResponse(
        Long id,
        String name,
        Visibility visibility,
        AuthorResponse author,

        /** Suma de flashcards + preguntas formales de la coleccion. */
        int numPreguntas,

        SubjectResponse subject,
        int corte,

        Instant createdAt,
        Instant updatedAt
) {}