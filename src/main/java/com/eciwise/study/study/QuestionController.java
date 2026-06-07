package com.eciwise.study.study;

import com.eciwise.study.study.dto.QuestionRequest;
import com.eciwise.study.study.dto.QuestionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST de preguntas formales.
 *
 * GET    /api/collections/{id}/questions   -> listar preguntas de una coleccion
 * POST   /api/collections/{id}/questions   -> crear pregunta (admin o monitor)
 * GET    /api/questions/{id}               -> ver pregunta
 * PUT    /api/questions/{id}               -> editar pregunta (admin o monitor)
 * DELETE /api/questions/{id}               -> eliminar pregunta (admin o monitor)
 */
@RestController
@RequestMapping("/api")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/collections/{collectionId}/questions")
    public List<QuestionResponse> listByCollection(@PathVariable Long collectionId) {
        return questionService.listByCollection(collectionId);
    }

    @PostMapping("/collections/{collectionId}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionResponse create(@PathVariable Long collectionId,
                                   @Valid @RequestBody QuestionRequest request) {
        return questionService.create(collectionId, request);
    }

    @GetMapping("/questions/{id}")
    public QuestionResponse get(@PathVariable Long id) {
        return questionService.get(id);
    }

    @PutMapping("/questions/{id}")
    public QuestionResponse update(@PathVariable Long id,
                                   @Valid @RequestBody QuestionRequest request) {
        return questionService.update(id, request);
    }

    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        questionService.delete(id);
    }
}
