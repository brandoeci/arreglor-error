package com.eciwise.study.study;

import com.eciwise.study.exception.ForbiddenOperationException;
import com.eciwise.study.exception.ResourceNotFoundException;
import com.eciwise.study.flashcard.CollectionService;
import com.eciwise.study.flashcard.FlashcardCollection;
import com.eciwise.study.study.dto.ClosedQuestionRequest;
import com.eciwise.study.study.dto.OpenQuestionRequest;
import com.eciwise.study.study.dto.QuestionRequest;
import com.eciwise.study.study.dto.QuestionResponse;
import com.eciwise.study.study.dto.TrueFalseQuestionRequest;
import com.eciwise.study.user.AppUser;
import com.eciwise.study.user.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestion de preguntas formales dentro de colecciones.
 *
 * Reglas de acceso:
 *  - Solo admin y monitor pueden crear, editar o eliminar preguntas.
 *  - Cualquier usuario con acceso a la coleccion puede listar/ver preguntas.
 *  - Los estudiantes NO pueden crear preguntas formales (solo flashcards).
 */
@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final CollectionService collectionService;
    private final CurrentUserService currentUserService;
    private final QuestionMapper mapper;

    public QuestionService(QuestionRepository questionRepository,
                           CollectionService collectionService,
                           CurrentUserService currentUserService,
                           QuestionMapper mapper) {
        this.questionRepository = questionRepository;
        this.collectionService = collectionService;
        this.currentUserService = currentUserService;
        this.mapper = mapper;
    }

    // -------------------------------------------------------------------------
    // Consultas
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<QuestionResponse> listByCollection(Long collectionId) {
        AppUser user = currentUserService.getOrCreate();
        FlashcardCollection collection = collectionService.findByIdOrThrow(collectionId);
        collectionService.ensureCanRead(collection, user);
        return questionRepository.findByCollection_Id(collectionId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuestionResponse get(Long id) {
        AppUser user = currentUserService.getOrCreate();
        Question question = findByIdOrThrow(id);
        collectionService.ensureCanRead(question.getCollection(), user);
        return mapper.toResponse(question);
    }

    // -------------------------------------------------------------------------
    // CRUD (solo admin y monitor)
    // -------------------------------------------------------------------------

    @Transactional
    public QuestionResponse create(Long collectionId, QuestionRequest request) {
        AppUser user = currentUserService.getOrCreate();
        ensureCanManageQuestions(user);

        FlashcardCollection collection = collectionService.findByIdOrThrow(collectionId);
        collectionService.ensureCanModify(collection, user);

        Question question = buildQuestion(request, collection);
        return mapper.toResponse(questionRepository.save(question));
    }

    @Transactional
    public QuestionResponse update(Long id, QuestionRequest request) {
        AppUser user = currentUserService.getOrCreate();
        ensureCanManageQuestions(user);

        Question existing = findByIdOrThrow(id);
        collectionService.ensureCanModify(existing.getCollection(), user);

        validateTypeMatch(existing, request);
        updateQuestion(existing, request);

        return mapper.toResponse(questionRepository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        AppUser user = currentUserService.getOrCreate();
        ensureCanManageQuestions(user);

        Question question = findByIdOrThrow(id);
        collectionService.ensureCanModify(question.getCollection(), user);

        questionRepository.delete(question);
    }

    // -------------------------------------------------------------------------
    // Helper compartido con StudySessionService
    // -------------------------------------------------------------------------

    public Question findByIdOrThrow(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pregunta no encontrada: " + id));
    }

    // -------------------------------------------------------------------------
    // Helpers privados
    // -------------------------------------------------------------------------

    private void ensureCanManageQuestions(AppUser user) {
        if (!collectionService.isAdmin(user) && !collectionService.isMonitor(user)) {
            throw new ForbiddenOperationException(
                    "Solo admin y monitor pueden gestionar preguntas formales. "
                    + "Los estudiantes pueden crear flashcards.");
        }
    }

    private Question buildQuestion(QuestionRequest request, FlashcardCollection collection) {
        return switch (request.getType()) {
            case TRUE_FALSE -> {
                TrueFalseQuestionRequest r = (TrueFalseQuestionRequest) request;
                yield TrueFalseQuestion.builder()
                        .collection(collection)
                        .questionText(r.getQuestionText().trim())
                        .correctAnswer(String.valueOf(r.getCorrectValue()))
                        .correctValue(r.getCorrectValue())
                        .build();
            }
            case OPEN -> {
                OpenQuestionRequest r = (OpenQuestionRequest) request;
                yield OpenQuestion.builder()
                        .collection(collection)
                        .questionText(r.getQuestionText().trim())
                        .correctAnswer(r.getCorrectAnswer().trim())
                        .hint(r.getHint())
                        .build();
            }
            case CLOSED -> {
                ClosedQuestionRequest r = (ClosedQuestionRequest) request;
                validateClosedOptions(r);
                yield ClosedQuestion.builder()
                        .collection(collection)
                        .questionText(r.getQuestionText().trim())
                        .correctAnswer(r.getCorrectAnswer().trim())
                        .options(r.getOptions())
                        .build();
            }
            case FLASHCARD -> throw new ForbiddenOperationException(
                    "Las flashcards se crean desde el endpoint de flashcards, "
                    + "no desde preguntas formales.");
        };
    }

    private void updateQuestion(Question existing, QuestionRequest request) {
        existing.setQuestionText(request.getQuestionText().trim());

        switch (request.getType()) {
            case TRUE_FALSE -> {
                TrueFalseQuestionRequest r = (TrueFalseQuestionRequest) request;
                TrueFalseQuestion tf = (TrueFalseQuestion) existing;
                tf.setCorrectValue(r.getCorrectValue());
                tf.setCorrectAnswer(String.valueOf(r.getCorrectValue()));
            }
            case OPEN -> {
                OpenQuestionRequest r = (OpenQuestionRequest) request;
                OpenQuestion oq = (OpenQuestion) existing;
                oq.setCorrectAnswer(r.getCorrectAnswer().trim());
                oq.setHint(r.getHint());
            }
            case CLOSED -> {
                ClosedQuestionRequest r = (ClosedQuestionRequest) request;
                validateClosedOptions(r);
                ClosedQuestion cq = (ClosedQuestion) existing;
                cq.setCorrectAnswer(r.getCorrectAnswer().trim());
                cq.setOptions(r.getOptions());
            }
            default -> throw new ForbiddenOperationException("Tipo de pregunta no soportado.");
        }
    }

    private void validateTypeMatch(Question existing, QuestionRequest request) {
        if (existing.getType() != request.getType()) {
            throw new ForbiddenOperationException(
                    "No se puede cambiar el tipo de una pregunta existente. "
                    + "Elimina y crea una nueva.");
        }
    }

    private void validateClosedOptions(ClosedQuestionRequest request) {
        boolean correctInOptions = request.getOptions().stream()
                .anyMatch(o -> o.trim().equalsIgnoreCase(request.getCorrectAnswer().trim()));
        if (!correctInOptions) {
            throw new ForbiddenOperationException(
                    "La respuesta correcta debe estar entre las opciones.");
        }
    }
}
