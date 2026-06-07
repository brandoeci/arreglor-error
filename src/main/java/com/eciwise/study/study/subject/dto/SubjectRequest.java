package com.eciwise.study.study.subject.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request para crear o actualizar una materia.
 *
 * @param name nombre unico de la materia (ej: "Calculo I")
 * @param code codigo corto opcional (ej: "MATE101")
 */
public record SubjectRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 50) String code
) {}