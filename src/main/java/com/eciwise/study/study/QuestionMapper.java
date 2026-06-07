package com.eciwise.study.study;

import com.eciwise.study.study.dto.QuestionResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class QuestionMapper {

    public QuestionResponse toResponse(Question question) {
        Boolean correctValue = null;
        String hint = null;
        List<String> options = null;

        if (question instanceof TrueFalseQuestion tf) {
            correctValue = tf.isCorrectValue();
        } else if (question instanceof OpenQuestion oq) {
            hint = oq.getHint();
        } else if (question instanceof ClosedQuestion cq) {
            options = cq.getOptions();
        }

        return new QuestionResponse(
                question.getId(),
                question.getCollection().getId(),
                question.getType(),
                question.getQuestionText(),
                question.getCorrectAnswer(),
                correctValue,
                hint,
                options,
                question.getCreatedAt()
        );
    }
}