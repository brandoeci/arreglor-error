package com.eciwise.study.study;

import com.eciwise.study.flashcard.Flashcard;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Pregunta asignada a una sesion de estudio.
 *
 * Exactamente uno de los campos question o flashcard debe ser no nulo:
 *  - question  : para preguntas formales (T/F, Abierta, Cerrada)
 *  - flashcard : para flashcards clasicas (autoevaluacion)
 *
 * El CHECK constraint a nivel de BD garantiza esta regla.
 * Ver migracion SQL en el diseno.
 */
@Entity
@Table(name = "session_questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class SessionQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private StudySession session;

    /** Pregunta formal (T/F, Abierta, Cerrada). Null si es flashcard. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    private Question question;

    /** Flashcard clasica. Null si es pregunta formal. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flashcard_id")
    private Flashcard flashcard;

    /** Orden de la pregunta dentro de la sesion (1-based). */
    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    /**
     * Respuesta que ingreso el usuario.
     * NULL mientras no ha respondido.
     * Para flashcards: "true" si la sabia, "false" si no.
     */
    @Column(name = "user_answer", columnDefinition = "text")
    private String userAnswer;

    /**
     * Si la respuesta fue correcta.
     * NULL mientras no ha respondido.
     * Para preguntas abiertas: true si similitud >= 60%.
     * Para flashcards: true si el usuario indico que la sabia.
     */
    @Column(name = "is_correct")
    private Boolean correct;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
