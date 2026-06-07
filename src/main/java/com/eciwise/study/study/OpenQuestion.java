package com.eciwise.study.study;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Pregunta de respuesta abierta.
 *
 * La respuesta del estudiante se evalua comparandola con correctAnswer
 * usando similitud de Jaccard sobre tokens (umbral >= 60%).
 * Ver: OpenAnswerEvaluator
 *
 * El campo hint es opcional y se puede mostrar al estudiante como ayuda.
 */
@Entity
@DiscriminatorValue("OPEN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class OpenQuestion extends Question {

    /** Pista opcional que puede mostrarse al estudiante. */
    @Column(name = "open_hint", columnDefinition = "text")
    private String hint;
}
