package com.eciwise.study.study;

/**
 * Estado de una sesion de estudio.
 *
 * IN_PROGRESS : la sesion esta activa, el estudiante aun puede responder preguntas.
 * COMPLETED   : la sesion fue cerrada, el score ya fue calculado y queda en historial.
 */
public enum SessionStatus {
    IN_PROGRESS,
    COMPLETED
}
