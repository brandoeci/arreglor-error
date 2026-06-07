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
 * Pregunta de verdadero o falso.
 *
 * correctAnswer (heredado) se sincroniza con correctValue:
 *   correctValue = true  -> correctAnswer = "true"
 *   correctValue = false -> correctAnswer = "false"
 *
 * Al evaluar la respuesta del estudiante se compara con correctValue usando:
 *   Boolean.parseBoolean(userAnswer.trim())
 */
@Entity
@DiscriminatorValue("TRUE_FALSE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TrueFalseQuestion extends Question {

    @Column(name = "tf_correct_value", nullable = false)
    private boolean correctValue;
}
