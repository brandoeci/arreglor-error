package com.eciwise.study.study;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    /** Todas las preguntas de una coleccion sin importar tipo. */
    List<Question> findByCollection_Id(Long collectionId);

    /** Preguntas de una coleccion filtradas por tipo especifico. */
    List<Question> findByCollection_IdAndType(Long collectionId, QuestionType type);

    /**
     * Preguntas formales (TRUE_FALSE, OPEN, CLOSED) de todas las colecciones
     * accesibles para una materia y corte dados.
     * Usado por StudySessionService para construir el pool del Parcial/Repaso.
     *
     * Colecciones accesibles = publicas O propias del usuario.
     */
    @Query("select q from Question q "
            + "where q.collection.subject.id = :subjectId "
            + "and q.collection.corte = :corte "
            + "and (q.collection.visibility = com.eciwise.study.flashcard.Visibility.PUBLIC "
            + "     or q.collection.author.id = :userId) "
            + "and (:type is null or q.type = :type)")
    List<Question> findAccessibleBySubjectAndCorte(
            @Param("subjectId") Long subjectId,
            @Param("corte") int corte,
            @Param("userId") Long userId,
            @Param("type") QuestionType type);

    /** Cuenta preguntas de una coleccion (para numPreguntas en CollectionResponse). */
    long countByCollection_Id(Long collectionId);
}
