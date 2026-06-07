package com.eciwise.study.study;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calcula cuantas preguntas se deben generar en una sesion PARCIAL.
 *
 * Formula:
 *   diasRestantes = dias entre hoy y la fecha del parcial
 *   dayBonus      = clamp(diasRestantes, 0, 10)        -> 0 a 10
 *   gradeBonus    = round((targetGrade / 5.0) * 5)     -> 0 a 5
 *   total         = clamp(20 + dayBonus + gradeBonus, 20, 35)
 *
 * Ejemplos:
 *   1 dia  + nota 3.0 -> 20 + 1 + 3 = 24 preguntas
 *   5 dias + nota 4.0 -> 20 + 5 + 4 = 29 preguntas
 *   7 dias + nota 5.0 -> 20 + 7 + 5 = 32 preguntas
 *  10 dias + nota 5.0 -> 20 + 10 + 5 = 35 preguntas (maximo)
 *   0 dias + nota 5.0 -> 20 + 0 + 5 = 25 preguntas
 */
@Component
public class ParcialQuestionCalculator {

    private static final int MIN_QUESTIONS = 20;
    private static final int MAX_QUESTIONS = 35;

    public int calculate(LocalDate examDate, double targetGrade) {
        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), examDate);

        int dayBonus   = (int) Math.min(Math.max(daysLeft, 0), 10);
        int gradeBonus = (int) Math.round((targetGrade / 5.0) * 5.0);

        int total = MIN_QUESTIONS + dayBonus + gradeBonus;
        return Math.min(total, MAX_QUESTIONS);
    }
}
