package com.eciwise.study.study;

/**
 * Modo de una sesion de estudio.
 *
 * PARCIAL : simulacro de examen — calcula el numero de preguntas segun
 *           dias restantes y meta de nota. Solo usa preguntas formales
 *           (TRUE_FALSE, OPEN, CLOSED).
 *
 * REPASO  : practica libre — el estudiante elige el tipo de pregunta
 *           (TRUE_FALSE, OPEN, CLOSED, FLASHCARD o TODO).
 */
public enum SessionMode {
    PARCIAL,
    REPASO
}
