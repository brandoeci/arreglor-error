package com.eciwise.study.study;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Pregunta cerrada de seleccion multiple.
 *
 * Las opciones se almacenan en la tabla question_options.
 * Reglas de validacion (aplicadas en QuestionService):
 *   - Minimo 2 opciones, maximo 5.
 *   - correctAnswer (heredado) debe estar entre las opciones.
 *
 * Al evaluar la respuesta del estudiante se compara por igualdad exacta
 * (ignorando mayusculas/minusculas) con correctAnswer.
 */
@Entity
@DiscriminatorValue("CLOSED")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ClosedQuestion extends Question {

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "question_options",
            joinColumns = @JoinColumn(name = "question_id")
    )
    @Column(name = "option_text", nullable = false, length = 500)
    @Builder.Default
    private List<String> options = new ArrayList<>();
}
