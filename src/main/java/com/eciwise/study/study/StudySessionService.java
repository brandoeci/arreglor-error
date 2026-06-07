package com.eciwise.study.study;

import com.eciwise.study.exception.ForbiddenOperationException;
import com.eciwise.study.exception.ResourceNotFoundException;
import com.eciwise.study.flashcard.Flashcard;
import com.eciwise.study.flashcard.FlashcardRepository;
import com.eciwise.study.study.dto.AnswerRequest;
import com.eciwise.study.study.dto.AnswerResponse;
import com.eciwise.study.study.dto.HistoryResponse;
import com.eciwise.study.study.dto.ParcialSessionRequest;
import com.eciwise.study.study.dto.RepasoSessionRequest;
import com.eciwise.study.study.dto.ScoreResponse;
import com.eciwise.study.study.dto.StudySessionResponse;
import com.eciwise.study.study.subject.Subject;
import com.eciwise.study.study.subject.SubjectService;
import com.eciwise.study.user.AppUser;
import com.eciwise.study.user.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Logica principal del modulo de estudio.
 *
 * Flujo completo:
 *  1. El estudiante elige materia + corte.
 *  2. Elige modo: PARCIAL o REPASO.
 *  3. El sistema arma el pool de preguntas de todas las colecciones
 *     accesibles que coincidan con esa materia y corte.
 *  4. El estudiante responde las preguntas una a una.
 *  5. Al completar la sesion, se calcula el score sobre 5.0.
 *  6. La sesion queda en el historial.
 */
@Service
public class StudySessionService {

    private final StudySessionRepository sessionRepository;
    private final SessionQuestionRepository sessionQuestionRepository;
    private final QuestionRepository questionRepository;
    private final FlashcardRepository flashcardRepository;
    private final SubjectService subjectService;
    private final CurrentUserService currentUserService;
    private final ParcialQuestionCalculator calculator;
    private final OpenAnswerEvaluator openAnswerEvaluator;
    private final StudySessionMapper mapper;

    public StudySessionService(StudySessionRepository sessionRepository,
                               SessionQuestionRepository sessionQuestionRepository,
                               QuestionRepository questionRepository,
                               FlashcardRepository flashcardRepository,
                               SubjectService subjectService,
                               CurrentUserService currentUserService,
                               ParcialQuestionCalculator calculator,
                               OpenAnswerEvaluator openAnswerEvaluator,
                               StudySessionMapper mapper) {
        this.sessionRepository = sessionRepository;
        this.sessionQuestionRepository = sessionQuestionRepository;
        this.questionRepository = questionRepository;
        this.flashcardRepository = flashcardRepository;
        this.subjectService = subjectService;
        this.currentUserService = currentUserService;
        this.calculator = calculator;
        this.openAnswerEvaluator = openAnswerEvaluator;
        this.mapper = mapper;
    }

    // -------------------------------------------------------------------------
    // Iniciar sesion PARCIAL
    // -------------------------------------------------------------------------

    @Transactional
    public StudySessionResponse startParcial(ParcialSessionRequest request) {
        AppUser user = currentUserService.getOrCreate();
        Subject subject = subjectService.findByIdOrThrow(request.subjectId());

        int questionCount = calculator.calculate(request.examDate(), request.targetGrade());

        // Pool: solo preguntas formales (T/F, Abierta, Cerrada) — sin flashcards
        List<Question> pool = questionRepository.findAccessibleBySubjectAndCorte(
                subject.getId(), request.corte(), user.getId(), null);

        if (pool.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No hay preguntas disponibles para " + subject.getName()
                            + " corte " + request.corte()
                            + ". Pide a tu monitor que cargue preguntas.");
        }

        List<Question> selected = selectRandom(pool, questionCount);

        StudySession session = StudySession.builder()
                .user(user)
                .subject(subject)
                .corte(request.corte())
                .mode(SessionMode.PARCIAL)
                .examDate(request.examDate())
                .targetGrade(request.targetGrade())
                .questionCount(selected.size())
                .build();

        StudySession saved = sessionRepository.save(session);
        assignQuestions(saved, selected, null);

        return mapper.toResponse(saved,
                sessionQuestionRepository.findBySession_IdOrderByOrderIndex(saved.getId()));
    }

    // -------------------------------------------------------------------------
    // Iniciar sesion REPASO
    // -------------------------------------------------------------------------

    @Transactional
    public StudySessionResponse startRepaso(RepasoSessionRequest request) {
        AppUser user = currentUserService.getOrCreate();
        Subject subject = subjectService.findByIdOrThrow(request.subjectId());

        List<Question> questionPool = new ArrayList<>();
        List<Flashcard> flashcardPool = new ArrayList<>();

        QuestionType type = request.questionType();

        if (type == null || type == QuestionType.FLASHCARD) {
            // Incluir flashcards
            flashcardPool = flashcardRepository
                    .findAccessibleBySubjectAndCorte(
                            subject.getId(), request.corte(), user.getId());
        }

        if (type == null || type != QuestionType.FLASHCARD) {
            // Incluir preguntas formales (filtradas por tipo si se especifico)
            QuestionType formalType = (type == null) ? null : type;
            questionPool = questionRepository.findAccessibleBySubjectAndCorte(
                    subject.getId(), request.corte(), user.getId(), formalType);
        }

        if (questionPool.isEmpty() && flashcardPool.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No hay preguntas disponibles para " + subject.getName()
                            + " corte " + request.corte() + ".");
        }

        StudySession session = StudySession.builder()
                .user(user)
                .subject(subject)
                .corte(request.corte())
                .mode(SessionMode.REPASO)
                .repasoType(type)
                .questionCount(questionPool.size() + flashcardPool.size())
                .build();

        StudySession saved = sessionRepository.save(session);
        assignQuestions(saved, questionPool, flashcardPool);

        return mapper.toResponse(saved,
                sessionQuestionRepository.findBySession_IdOrderByOrderIndex(saved.getId()));
    }

    // -------------------------------------------------------------------------
    // Responder una pregunta
    // -------------------------------------------------------------------------

    @Transactional
    public AnswerResponse answer(Long sessionId, AnswerRequest request) {
        AppUser user = currentUserService.getOrCreate();
        StudySession session = findSessionOrThrow(sessionId);
        ensureOwner(session, user);
        ensureInProgress(session);

        SessionQuestion sq = sessionQuestionRepository.findById(request.sessionQuestionId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pregunta de sesion no encontrada: " + request.sessionQuestionId()));

        if (!sq.getSession().getId().equals(sessionId)) {
            throw new ForbiddenOperationException(
                    "La pregunta no pertenece a esta sesion.");
        }

        if (sq.getUserAnswer() != null) {
            throw new ForbiddenOperationException(
                    "Esta pregunta ya fue respondida.");
        }

        boolean correct = evaluate(sq, request.answer());
        sq.setUserAnswer(request.answer());
        sq.setCorrect(correct);
        sessionQuestionRepository.save(sq);

        String correctAnswer = sq.getQuestion() != null
                ? sq.getQuestion().getCorrectAnswer()
                : sq.getFlashcard().getAnswer();

        String feedback = correct
                ? "¡Correcto!"
                : "Incorrecto. La respuesta era: " + correctAnswer;

        return new AnswerResponse(sq.getId(), correct, correctAnswer, feedback);
    }

    // -------------------------------------------------------------------------
    // Completar sesion y calcular score
    // -------------------------------------------------------------------------

    @Transactional
    public ScoreResponse complete(Long sessionId) {
        AppUser user = currentUserService.getOrCreate();
        StudySession session = findSessionOrThrow(sessionId);
        ensureOwner(session, user);
        ensureInProgress(session);

        long pending = sessionQuestionRepository
                .countBySession_IdAndUserAnswerIsNull(sessionId);

        if (pending > 0) {
            throw new ForbiddenOperationException(
                    "Aun tienes " + pending + " pregunta(s) sin responder.");
        }

        List<SessionQuestion> questions =
                sessionQuestionRepository.findBySession_IdOrderByOrderIndex(sessionId);

        long correct = questions.stream()
                .filter(sq -> Boolean.TRUE.equals(sq.getCorrect()))
                .count();

        int total = questions.size();
        double score = total == 0 ? 0.0
                : Math.round(((double) correct / total) * 5.0 * 10.0) / 10.0;

        session.setScore(score);
        session.setStatus(SessionStatus.COMPLETED);
        sessionRepository.save(session);

        String feedback = buildFeedback(score);
        return new ScoreResponse(sessionId, total, (int) correct, score, feedback);
    }

    // -------------------------------------------------------------------------
    // Consultas
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public StudySessionResponse get(Long sessionId) {
        AppUser user = currentUserService.getOrCreate();
        StudySession session = findSessionOrThrow(sessionId);
        ensureOwner(session, user);
        return mapper.toResponse(session,
                sessionQuestionRepository.findBySession_IdOrderByOrderIndex(sessionId));
    }

    @Transactional(readOnly = true)
    public List<HistoryResponse> getHistory(Long subjectId, Integer corte, SessionMode mode) {
        AppUser user = currentUserService.getOrCreate();
        List<StudySession> sessions;

        if (subjectId != null && corte != null && mode != null) {
            sessions = sessionRepository
                    .findByUser_IdAndStatusAndSubject_IdAndCorteOrderByUpdatedAtDesc(
                            user.getId(), SessionStatus.COMPLETED, subjectId, corte)
                    .stream()
                    .filter(s -> s.getMode() == mode)
                    .toList();
        } else if (subjectId != null && corte != null) {
            sessions = sessionRepository
                    .findByUser_IdAndStatusAndSubject_IdAndCorteOrderByUpdatedAtDesc(
                            user.getId(), SessionStatus.COMPLETED, subjectId, corte);
        } else if (subjectId != null) {
            sessions = sessionRepository
                    .findByUser_IdAndStatusAndSubject_IdOrderByUpdatedAtDesc(
                            user.getId(), SessionStatus.COMPLETED, subjectId);
        } else if (mode != null) {
            sessions = sessionRepository
                    .findByUser_IdAndStatusAndModeOrderByUpdatedAtDesc(
                            user.getId(), SessionStatus.COMPLETED, mode);
        } else {
            sessions = sessionRepository
                    .findByUser_IdAndStatusOrderByUpdatedAtDesc(
                            user.getId(), SessionStatus.COMPLETED);
        }

        return sessions.stream().map(mapper::toHistoryResponse).toList();
    }

    // -------------------------------------------------------------------------
    // Helpers privados
    // -------------------------------------------------------------------------

    private List<Question> selectRandom(List<Question> pool, int count) {
        List<Question> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled);
        return shuffled.subList(0, Math.min(count, shuffled.size()));
    }

    private void assignQuestions(StudySession session,
                                 List<Question> questions,
                                 List<Flashcard> flashcards) {
        List<SessionQuestion> all = new ArrayList<>();
        int index = 1;

        for (Question q : questions) {
            all.add(SessionQuestion.builder()
                    .session(session)
                    .question(q)
                    .orderIndex(index++)
                    .build());
        }

        if (flashcards != null) {
            for (Flashcard fc : flashcards) {
                all.add(SessionQuestion.builder()
                        .session(session)
                        .flashcard(fc)
                        .orderIndex(index++)
                        .build());
            }
        }

        // Mezclar para que no vayan todas las formales primero
        Collections.shuffle(all);
        // Reasignar indices tras mezclar
        for (int i = 0; i < all.size(); i++) {
            all.get(i).setOrderIndex(i + 1);
        }

        sessionQuestionRepository.saveAll(all);
    }

    private boolean evaluate(SessionQuestion sq, String userAnswer) {
        if (sq.getQuestion() != null) {
            Question q = sq.getQuestion();
            if (q instanceof TrueFalseQuestion tf) {
                return String.valueOf(tf.isCorrectValue())
                        .equalsIgnoreCase(userAnswer.trim());
            }
            if (q instanceof ClosedQuestion) {
                return q.getCorrectAnswer().trim()
                        .equalsIgnoreCase(userAnswer.trim());
            }
            if (q instanceof OpenQuestion) {
                return openAnswerEvaluator.evaluate(userAnswer, q.getCorrectAnswer());
            }
        }
        // Flashcard: autoevaluacion — el usuario indica si la sabia
        return Boolean.parseBoolean(userAnswer.trim());
    }

    private StudySession findSessionOrThrow(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sesion no encontrada: " + id));
    }

    private void ensureOwner(StudySession session, AppUser user) {
        if (!session.getUser().getId().equals(user.getId())) {
            throw new ForbiddenOperationException(
                    "No tienes acceso a esta sesion.");
        }
    }

    private void ensureInProgress(StudySession session) {
        if (session.getStatus() != SessionStatus.IN_PROGRESS) {
            throw new ForbiddenOperationException(
                    "Esta sesion ya fue completada.");
        }
    }

    private String buildFeedback(double score) {
        if (score >= 4.5) return "¡Excelente! Dominas el tema.";
        if (score >= 3.5) return "¡Bien! Sigue practicando para mejorar.";
        if (score >= 3.0) return "Aprobado, pero hay margen de mejora.";
        return "Necesitas repasar más este tema.";
    }
}