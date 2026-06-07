package com.eciwise.study.study;

import com.eciwise.study.flashcard.FlashcardCollection;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Pregunta formal dentro de una coleccion.
 * Solo admin y monitor pueden crear, editar o eliminar preguntas.
 *
 * Las subclases concretas son:
 *   - TrueFalseQuestion  (discriminador: TRUE_FALSE)
 *   - OpenQuestion       (discriminador: OPEN)
 *   - ClosedQuestion     (discriminador: CLOSED)
 *
 * La herencia es SINGLE_TABLE: todas las subclases comparten la tabla "questions"
 * y se diferencian por el campo question_type.
 *
 * Las preguntas heredan materia y corte de su coleccion — no tienen esos
 * campos propios. Una coleccion agrupa preguntas del mismo tema y corte.
 */
@Entity
@Table(name = "questions")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "question_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EntityListeners(AuditingEntityListener.class)
public abstract class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Coleccion a la que pertenece la pregunta.
     * A traves de la coleccion se accede a la materia y el corte.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "collection_id", nullable = false)
    private FlashcardCollection collection;

    /** Enunciado de la pregunta que ve el estudiante. */
    @Column(name = "question_text", nullable = false, columnDefinition = "text")
    private String questionText;

    /**
     * Respuesta correcta en texto plano.
     * - TrueFalse : "true" o "false"
     * - Open      : texto de referencia (se compara por similitud)
     * - Closed    : debe coincidir exactamente con una de las opciones
     */
    @Column(name = "correct_answer", nullable = false, columnDefinition = "text")
    private String correctAnswer;

    /**
     * Tipo de pregunta leido del discriminador.
     * insertable=false, updatable=false porque lo maneja JPA automaticamente.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", insertable = false, updatable = false, length = 20)
    private QuestionType type;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
