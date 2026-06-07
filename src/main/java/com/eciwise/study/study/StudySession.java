package com.eciwise.study.study;

import com.eciwise.study.study.subject.Subject;
import com.eciwise.study.user.AppUser;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Sesion de estudio iniciada por un estudiante.
 *
 * El estudiante elige materia + corte y el sistema agrega preguntas de
 * todas las colecciones accesibles que coincidan con esos parametros.
 *
 * Modo PARCIAL: configura dias restantes y meta de nota.
 *              El sistema calcula cuantas preguntas generar (min 20, max 35).
 *              Solo usa preguntas formales (T/F, Abierta, Cerrada).
 *
 * Modo REPASO:  el estudiante elige el tipo de pregunta
 *              (TRUE_FALSE, OPEN, CLOSED, FLASHCARD o null = TODAS).
 */
@Entity
@Table(name = "study_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class StudySession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    /** Materia sobre la que se estudio. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    /** Corte del semestre sobre el que se estudio. */
    @Column(nullable = false)
    private int corte;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SessionMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    @Builder.Default
    private SessionStatus status = SessionStatus.IN_PROGRESS;

    // --- Campos exclusivos de PARCIAL ---

    /** Fecha del parcial (solo modo PARCIAL). */
    @Column(name = "exam_date")
    private LocalDate examDate;

    /** Nota objetivo 0.0 - 5.0 (solo modo PARCIAL). */
    @Column(name = "target_grade")
    private Double targetGrade;

    /** Numero de preguntas calculado por el algoritmo. */
    @Column(name = "question_count")
    private Integer questionCount;

    // --- Campos exclusivos de REPASO ---

    /**
     * Tipo de pregunta elegido para el repaso.
     * NULL significa TODAS (T/F + Abierta + Cerrada + Flashcard).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "repaso_type", length = 20)
    private QuestionType repasoType;

    // --- Score final ---

    /**
     * Nota obtenida sobre 5.0 al completar la sesion.
     * NULL mientras la sesion esta IN_PROGRESS.
     */
    @Column(name = "score")
    private Double score;

    @Builder.Default
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SessionQuestion> sessionQuestions = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}