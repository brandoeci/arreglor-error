package com.eciwise.study.study;

import com.eciwise.study.flashcard.Flashcard;
import com.eciwise.study.study.dto.HistoryResponse;
import com.eciwise.study.study.dto.SessionQuestionResponse;
import com.eciwise.study.study.dto.StudySessionResponse;
import com.eciwise.study.study.subject.SubjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StudySessionMapper {

    private final SubjectMapper subjectMapper;

    public StudySessionMapper(SubjectMapper subjectMapper) {
        this.subjectMapper = subjectMapper;
    }

    public StudySessionResponse toResponse(StudySession session,
                                           List<SessionQuestion> questions) {
        return new StudySessionResponse(
                session.getId(),
                session.getMode(),
                session.getStatus(),
                subjectMapper.toResponse(session.getSubject()),
                session.getCorte(),
                session.getExamDate(),
                session.getTargetGrade(),
                session.getQuestionCount(),
                session.getRepasoType(),
                session.getScore(),
                questions.stream().map(this::toQuestionResponse).toList(),
                session.getCreatedAt()
        );
    }

    public SessionQuestionResponse toQuestionResponse(SessionQuestion sq) {
        boolean answered = sq.getUserAnswer() != null;

        // Campos que dependen del tipo
        QuestionType type;
        String questionText;
        List<String> options = null;
        String hint = null;
        String correctAnswer = null;

        if (sq.getQuestion() != null) {
            Question q = sq.getQuestion();
            type = q.getType();
            questionText = q.getQuestionText();

            if (q instanceof ClosedQuestion cq) {
                options = cq.getOptions();
            } else if (q instanceof OpenQuestion oq) {
                hint = oq.getHint();
            }

            // Solo se revela la respuesta correcta despues de responder
            if (answered) {
                correctAnswer = q.getCorrectAnswer();
            }
        } else {
            // Es una flashcard
            Flashcard fc = sq.getFlashcard();
            type = QuestionType.FLASHCARD;
            questionText = fc.getQuestion();

            if (answered) {
                correctAnswer = fc.getAnswer();
            }
        }

        return new SessionQuestionResponse(
                sq.getId(),
                sq.getOrderIndex(),
                type,
                questionText,
                options,
                hint,
                sq.getUserAnswer(),
                sq.getCorrect(),
                correctAnswer
        );
    }

    public HistoryResponse toHistoryResponse(StudySession session) {
        String feedback = buildFeedback(session.getScore());
        return new HistoryResponse(
                session.getId(),
                session.getMode(),
                subjectMapper.toResponse(session.getSubject()),
                session.getCorte(),
                session.getQuestionCount(),
                session.getScore(),
                feedback,
                session.getUpdatedAt()
        );
    }

    private String buildFeedback(Double score) {
        if (score == null) return null;
        if (score >= 4.5) return "¡Excelente! Dominas el tema.";
        if (score >= 3.5) return "¡Bien! Sigue practicando para mejorar.";
        if (score >= 3.0) return "Aprobado, pero hay margen de mejora.";
        return "Necesitas repasar más este tema.";
    }
}