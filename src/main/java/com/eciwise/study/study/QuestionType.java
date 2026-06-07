package com.eciwise.study.study;

/**
 * Tipo de pregunta dentro de una sesion de estudio.
 *
 * TRUE_FALSE : pregunta de verdadero o falso
 * OPEN       : pregunta de respuesta abierta (evaluada por similitud de texto)
 * CLOSED     : pregunta de seleccion multiple con opciones
 * FLASHCARD  : flashcard clasica (autoevaluacion: el usuario indica si la sabia)
 *
 * FLASHCARD se usa unicamente como filtro en el modo Repaso.
 * Las flashcards no son entidades Question — viven en la tabla flashcards.
 */
public enum QuestionType {
    TRUE_FALSE,
    OPEN,
    CLOSED,
    FLASHCARD
}
