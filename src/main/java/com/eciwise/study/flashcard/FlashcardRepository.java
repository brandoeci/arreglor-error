package com.eciwise.study.flashcard;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {

    List<Flashcard> findByCollection_Id(Long collectionId);

    /**
     * Flashcards accesibles para un usuario en una materia y corte dados.
     * Accesibles = colecciones publicas O colecciones propias del usuario.
     * Usado por StudySessionService para el modo Repaso con tipo FLASHCARD o TODAS.
     */
    @Query("select f from Flashcard f "
            + "where f.collection.subject.id = :subjectId "
            + "and f.collection.corte = :corte "
            + "and (f.collection.visibility = com.eciwise.study.flashcard.Visibility.PUBLIC "
            + "     or f.collection.author.id = :userId)")
    List<Flashcard> findAccessibleBySubjectAndCorte(
            @Param("subjectId") Long subjectId,
            @Param("corte") int corte,
            @Param("userId") Long userId);
}
