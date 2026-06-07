package com.eciwise.study.study;

import com.eciwise.study.study.dto.AnswerRequest;
import com.eciwise.study.study.dto.AnswerResponse;
import com.eciwise.study.study.dto.HistoryResponse;
import com.eciwise.study.study.dto.ParcialSessionRequest;
import com.eciwise.study.study.dto.RepasoSessionRequest;
import com.eciwise.study.study.dto.ScoreResponse;
import com.eciwise.study.study.dto.StudySessionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST del modulo de estudio.
 *
 * POST /api/study/parcial                -> Iniciar sesion PARCIAL
 * POST /api/study/repaso                 -> Iniciar sesion REPASO
 * GET  /api/study/sessions/{id}          -> Ver sesion
 * POST /api/study/sessions/{id}/answer   -> Responder pregunta
 * POST /api/study/sessions/{id}/complete -> Completar y ver score
 * GET  /api/study/history                -> Historial del usuario
 */
@RestController
@RequestMapping("/api/study")
public class StudySessionController {

    private final StudySessionService service;

    public StudySessionController(StudySessionService service) {
        this.service = service;
    }

    @PostMapping("/parcial")
    @ResponseStatus(HttpStatus.CREATED)
    public StudySessionResponse startParcial(@Valid @RequestBody ParcialSessionRequest request) {
        return service.startParcial(request);
    }

    @PostMapping("/repaso")
    @ResponseStatus(HttpStatus.CREATED)
    public StudySessionResponse startRepaso(@Valid @RequestBody RepasoSessionRequest request) {
        return service.startRepaso(request);
    }

    @GetMapping("/sessions/{id}")
    public StudySessionResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/sessions/{id}/answer")
    public AnswerResponse answer(@PathVariable Long id,
                                 @Valid @RequestBody AnswerRequest request) {
        return service.answer(id, request);
    }

    @PostMapping("/sessions/{id}/complete")
    public ScoreResponse complete(@PathVariable Long id) {
        return service.complete(id);
    }

    /**
     * Historial de sesiones completadas.
     * Filtros opcionales: subjectId, corte, mode (PARCIAL o REPASO).
     */
    @GetMapping("/history")
    public List<HistoryResponse> history(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Integer corte,
            @RequestParam(required = false) SessionMode mode) {
        return service.getHistory(subjectId, corte, mode);
    }
}
