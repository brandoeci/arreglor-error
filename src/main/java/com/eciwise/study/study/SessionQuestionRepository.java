package com.eciwise.study.study;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SessionQuestionRepository extends JpaRepository<SessionQuestion, Long> {

    /** Todas las preguntas de una sesion ordenadas por su posicion. */
    List<SessionQuestion> findBySession_IdOrderByOrderIndex(Long sessionId);

    /** Busca una pregunta especifica por sesion y posicion. */
    Optional<SessionQuestion> findBySession_IdAndOrderIndex(Long sessionId, int orderIndex);

    /** Cuenta cuantas preguntas de la sesion ya fueron respondidas. */
    long countBySession_IdAndUserAnswerIsNotNull(Long sessionId);

    /** Cuenta cuantas preguntas de la sesion aun no fueron respondidas. */
    long countBySession_IdAndUserAnswerIsNull(Long sessionId);
}
