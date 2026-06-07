package com.eciwise.study.flashcard;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FlashcardCollectionRepository extends JpaRepository<FlashcardCollection, Long> {

    // --- Consultas existentes ---

    List<FlashcardCollection> findByAuthor_Id(Long authorId);

    List<FlashcardCollection> findByVisibility(Visibility visibility);

    @Query("select c from FlashcardCollection c "
            + "where c.visibility = com.eciwise.study.flashcard.Visibility.PUBLIC "
            + "or c.author.id = :userId")
    List<FlashcardCollection> findVisibleTo(@Param("userId") Long userId);

    // --- Mis colecciones (author = usuario actual) con filtros opcionales ---

    @Query("select c from FlashcardCollection c "
            + "where c.author.id = :userId "
            + "and (:subjectId is null or c.subject.id = :subjectId) "
            + "and (:corte is null or c.corte = :corte)")
    List<FlashcardCollection> findMine(
            @Param("userId") Long userId,
            @Param("subjectId") Long subjectId,
            @Param("corte") Integer corte);

    // --- Colecciones publicas de otros usuarios con filtros opcionales ---

    @Query("select c from FlashcardCollection c "
            + "where c.visibility = com.eciwise.study.flashcard.Visibility.PUBLIC "
            + "and c.author.id <> :userId "
            + "and (:subjectId is null or c.subject.id = :subjectId) "
            + "and (:corte is null or c.corte = :corte)")
    List<FlashcardCollection> findPublicFromOthers(
            @Param("userId") Long userId,
            @Param("subjectId") Long subjectId,
            @Param("corte") Integer corte);
}