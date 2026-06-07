package com.eciwise.study.flashcard;

import com.eciwise.study.flashcard.dto.CollectionRequest;
import com.eciwise.study.flashcard.dto.CollectionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST de colecciones.
 *
 * GET  /api/collections              -> colecciones visibles al usuario actual
 * GET  /api/collections/mine         -> mis colecciones (filtros opcionales)
 * GET  /api/collections/public       -> colecciones publicas de otros (filtros opcionales)
 * GET  /api/collections/{id}         -> detalle de una coleccion
 * POST /api/collections              -> crear coleccion
 * PUT  /api/collections/{id}         -> editar coleccion
 * DELETE /api/collections/{id}       -> eliminar coleccion
 */
@RestController
@RequestMapping("/api/collections")
public class CollectionController {

    private final CollectionService collectionService;

    public CollectionController(CollectionService collectionService) {
        this.collectionService = collectionService;
    }

    @GetMapping
    public List<CollectionResponse> listVisible() {
        return collectionService.listVisible();
    }

    /**
     * Mis colecciones — pantalla "Mis colecciones" del frontend.
     *
     * @param subjectId filtro opcional por materia
     * @param corte     filtro opcional por corte (1, 2, 3...)
     */
    @GetMapping("/mine")
    public List<CollectionResponse> mine(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Integer corte) {
        return collectionService.listMine(subjectId, corte);
    }

    /**
     * Buscar colecciones — pantalla "Buscar colecciones" del frontend.
     * Solo devuelve colecciones publicas de otros usuarios.
     *
     * @param subjectId filtro opcional por materia
     * @param corte     filtro opcional por corte (1, 2, 3...)
     */
    @GetMapping("/public")
    public List<CollectionResponse> publicCollections(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Integer corte) {
        return collectionService.listPublic(subjectId, corte);
    }

    @GetMapping("/{id}")
    public CollectionResponse get(@PathVariable Long id) {
        return collectionService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CollectionResponse create(@Valid @RequestBody CollectionRequest request) {
        return collectionService.create(request);
    }

    @PutMapping("/{id}")
    public CollectionResponse update(@PathVariable Long id,
                                     @Valid @RequestBody CollectionRequest request) {
        return collectionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        collectionService.delete(id);
    }
}