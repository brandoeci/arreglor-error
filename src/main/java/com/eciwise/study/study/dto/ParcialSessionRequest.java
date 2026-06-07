package com.eciwise.study.study.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Request para iniciar una sesion en modo PARCIAL.
 *
 * Ejemplo:
 * {
 *   "subjectId": 3,
 *   "corte": 1,
 *   "examDate": "2025-11-20",
 *   "targetGrade": 4.5
 * }
 */
public record ParcialSessionRequest(
        @NotNull Long subjectId,
        @NotNull @Min(1) Integer corte,
        @NotNull @Future LocalDate examDate,
        @NotNull @DecimalMin("0.0") @DecimalMax("5.0") Double targetGrade
) {}
