package com.eciwise.study.study;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {

    /** Todas las sesiones del usuario, ordenadas de mas reciente a mas antigua. */
    List<StudySession> findByUser_IdOrderByCreatedAtDesc(Long userId);

    /** Historial: sesiones completadas del usuario, ordenadas de mas reciente a mas antigua. */
    List<StudySession> findByUser_IdAndStatusOrderByUpdatedAtDesc(Long userId, SessionStatus status);

    /** Historial filtrado por modo (PARCIAL o REPASO). */
    List<StudySession> findByUser_IdAndStatusAndModeOrderByUpdatedAtDesc(
            Long userId, SessionStatus status, SessionMode mode);

    /** Historial filtrado por materia. */
    List<StudySession> findByUser_IdAndStatusAndSubject_IdOrderByUpdatedAtDesc(
            Long userId, SessionStatus status, Long subjectId);

    /** Historial filtrado por materia y corte. */
    List<StudySession> findByUser_IdAndStatusAndSubject_IdAndCorteOrderByUpdatedAtDesc(
            Long userId, SessionStatus status, Long subjectId, int corte);
}
