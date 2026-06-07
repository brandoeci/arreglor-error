package com.eciwise.study.study.subject;

import com.eciwise.study.exception.ForbiddenOperationException;
import com.eciwise.study.exception.ResourceNotFoundException;
import com.eciwise.study.study.subject.dto.SubjectRequest;
import com.eciwise.study.study.subject.dto.SubjectResponse;
import com.eciwise.study.user.AppUser;
import com.eciwise.study.user.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestion de materias academicas.
 *
 * Reglas de acceso:
 *  - Cualquier usuario autenticado puede listar y consultar materias.
 *  - Solo admin y monitor pueden crear, editar o eliminar materias.
 *  - No se puede eliminar una materia que tenga colecciones asociadas
 *    (validacion se completara cuando FlashcardCollection tenga subjectId).
 */
@Service
public class SubjectService {

    static final String ROLE_ADMIN = "admin";
    static final String ROLE_MONITOR = "monitor";

    private final SubjectRepository subjectRepository;
    private final CurrentUserService currentUserService;
    private final SubjectMapper mapper;

    public SubjectService(SubjectRepository subjectRepository,
                          CurrentUserService currentUserService,
                          SubjectMapper mapper) {
        this.subjectRepository = subjectRepository;
        this.currentUserService = currentUserService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> listAll() {
        // Cualquier usuario autenticado puede listar materias
        currentUserService.getOrCreate();
        return subjectRepository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubjectResponse get(Long id) {
        currentUserService.getOrCreate();
        return mapper.toResponse(findByIdOrThrow(id));
    }

    @Transactional
    public SubjectResponse create(SubjectRequest request) {
        AppUser user = currentUserService.getOrCreate();
        ensureCanManage(user);
        ensureNameAvailable(request.name(), null);

        Subject subject = Subject.builder()
                .name(request.name().trim())
                .code(normalizeCode(request.code()))
                .build();

        return mapper.toResponse(subjectRepository.save(subject));
    }

    @Transactional
    public SubjectResponse update(Long id, SubjectRequest request) {
        AppUser user = currentUserService.getOrCreate();
        ensureCanManage(user);

        Subject subject = findByIdOrThrow(id);
        ensureNameAvailable(request.name(), id);

        subject.setName(request.name().trim());
        subject.setCode(normalizeCode(request.code()));

        return mapper.toResponse(subjectRepository.save(subject));
    }

    @Transactional
    public void delete(Long id) {
        AppUser user = currentUserService.getOrCreate();
        ensureCanManage(user);

        Subject subject = findByIdOrThrow(id);

        // TODO: cuando FlashcardCollection tenga subjectId, validar aqui
        // que no existan colecciones asociadas antes de eliminar.

        subjectRepository.delete(subject);
    }

    // --- helpers compartidos (package-private para uso de otros services) ---

    /**
     * Resuelve la materia por id o lanza ResourceNotFoundException.
     * Expuesto para que CollectionService pueda validar subjectId al crear/editar colecciones.
     */
    public Subject findByIdOrThrow(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Materia no encontrada: " + id));
    }

    // --- validaciones privadas ---

    private void ensureCanManage(AppUser user) {
        String role = user.getRole();
        if (!ROLE_ADMIN.equals(role) && !ROLE_MONITOR.equals(role)) {
            throw new ForbiddenOperationException(
                    "Solo admin y monitor pueden gestionar materias");
        }
    }

    private void ensureNameAvailable(String name, Long excludingId) {
        String trimmed = name.trim();
        subjectRepository.findByNameIgnoreCase(trimmed).ifPresent(existing -> {
            if (excludingId == null || !existing.getId().equals(excludingId)) {
                throw new ForbiddenOperationException(
                        "Ya existe una materia con el nombre: " + trimmed);
            }
        });
    }

    private String normalizeCode(String code) {
        if (code == null) return null;
        String trimmed = code.trim();
        return trimmed.isEmpty() ? null : trimmed.toUpperCase();
    }
}