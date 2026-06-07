package com.eciwise.study.study.subject.dto;

import java.time.Instant;

public record SubjectResponse(
        Long id,
        String name,
        String code,
        Instant createdAt,
        Instant updatedAt
) {}