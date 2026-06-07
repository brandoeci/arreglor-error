package com.eciwise.study.flashcard;

import com.eciwise.study.exception.ForbiddenOperationException;
import com.eciwise.study.exception.ResourceNotFoundException;
import com.eciwise.study.flashcard.dto.CollectionRequest;
import com.eciwise.study.flashcard.dto.CollectionResponse;
import com.eciwise.study.study.subject.Subject;
import com.eciwise.study.study.subject.SubjectService;
import com.eciwise.study.user.AppUser;
import com.eciwise.study.user.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CollectionService {

    static final String ROLE_ADMIN      = "admin";
    static final String ROLE_MONITOR    = "monitor";
    static final String ROLE_ESTUDIANTE = "estudiante";

    private final FlashcardCollectionRepository collectionRepository;
    private final CurrentUserService currentUserService;
    private final SubjectService subjectService;
    private final FlashcardMapper mapper;

    public CollectionService(FlashcardCollectionRepository collectionRepository,
                             CurrentUserService currentUserService,
                             SubjectService subjectService,
                             FlashcardMapper mapper) {
        this.collectionRepository = collectionRepository;
        this.currentUserService = currentUserService;
        this.subjectService = subjectService;
        this.mapper = mapper;
    }

    @Transactional
    public CollectionResponse create(CollectionRequest request) {
        AppUser user = currentUserService.getOrCreate();
        validateVisibility(request.visibility(), user);

        Subject subject = subjectService.findByIdOrThrow(request.subjectId());

        FlashcardCollection collection = FlashcardCollection.builder()
                .name(request.name())
                .author(user)
                .visibility(request.visibility())
                .subject(subject)
                .corte(request.corte())
                .build();

        return mapper.toResponse(collectionRepository.save(collection));
    }

    @Transactional(readOnly = true)
    public CollectionResponse get(Long id) {
        AppUser user = currentUserService.getOrCreate();
        FlashcardCollection collection = findByIdOrThrow(id);
        ensureCanRead(collection, user);
        return mapper.toResponse(collection);
    }

    @Transactional
    public CollectionResponse update(Long id, CollectionRequest request) {
        AppUser user = currentUserService.getOrCreate();
        FlashcardCollection collection = findByIdOrThrow(id);
        ensureCanModify(collection, user);
        validateVisibility(request.visibility(), user);

        Subject subject = subjectService.findByIdOrThrow(request.subjectId());

        collection.setName(request.name());
        collection.setVisibility(request.visibility());
        collection.setSubject(subject);
        collection.setCorte(request.corte());

        return mapper.toResponse(collectionRepository.save(collection));
    }

    @Transactional
    public void delete(Long id) {
        AppUser user = currentUserService.getOrCreate();
        FlashcardCollection collection = findByIdOrThrow(id);
        ensureCanModify(collection, user);
        collectionRepository.delete(collection);
    }

    @Transactional(readOnly = true)
    public List<CollectionResponse> listVisible() {
        AppUser user = currentUserService.getOrCreate();
        List<FlashcardCollection> collections = isAdmin(user) || isMonitor(user)
                ? collectionRepository.findAll()
                : collectionRepository.findVisibleTo(user.getId());
        return collections.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CollectionResponse> listMine(Long subjectId, Integer corte) {
        AppUser user = currentUserService.getOrCreate();
        return collectionRepository
                .findMine(user.getId(), subjectId, corte)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CollectionResponse> listPublic(Long subjectId, Integer corte) {
        AppUser user = currentUserService.getOrCreate();
        return collectionRepository
                .findPublicFromOthers(user.getId(), subjectId, corte)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public FlashcardCollection findByIdOrThrow(Long id) {
        return collectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coleccion no encontrada: " + id));
    }

    public void ensureCanRead(FlashcardCollection collection, AppUser user) {
        if (collection.getVisibility() == Visibility.PUBLIC) return;
        if (!isOwner(collection, user) && !isAdmin(user) && !isMonitor(user)) {
            throw new ResourceNotFoundException(
                    "Coleccion no encontrada: " + collection.getId());
        }
    }

    public void ensureCanModify(FlashcardCollection collection, AppUser user) {
        if (!isOwner(collection, user) && !isAdmin(user) && !isMonitor(user)) {
            throw new ForbiddenOperationException(
                    "No tienes permiso sobre esta coleccion");
        }
    }

    private void validateVisibility(Visibility visibility, AppUser user) {
        if (visibility == Visibility.PUBLIC && !isAdmin(user) && !isMonitor(user)) {
            throw new ForbiddenOperationException(
                    "Solo admin y monitor pueden crear colecciones publicas");
        }
    }

    public boolean isAdmin(AppUser user) {
        return ROLE_ADMIN.equals(user.getRole());
    }

    public boolean isMonitor(AppUser user) {
        return ROLE_MONITOR.equals(user.getRole());
    }

    private boolean isOwner(FlashcardCollection collection, AppUser user) {
        return collection.getAuthor().getId().equals(user.getId());
    }
}