package com.eciwise.study.study.subject;

import com.eciwise.study.study.subject.dto.SubjectResponse;
import org.springframework.stereotype.Component;

@Component
public class SubjectMapper {

    public SubjectResponse toResponse(Subject subject) {
        return new SubjectResponse(
                subject.getId(),
                subject.getName(),
                subject.getCode(),
                subject.getCreatedAt(),
                subject.getUpdatedAt()
        );
    }
}