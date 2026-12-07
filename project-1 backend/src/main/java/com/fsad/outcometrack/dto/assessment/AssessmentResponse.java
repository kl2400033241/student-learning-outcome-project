package com.fsad.outcometrack.dto.assessment;

import com.fsad.outcometrack.entity.enums.AssessmentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AssessmentResponse(
        Long id,
        Long courseId,
        String title,
        AssessmentType type,
        BigDecimal maxMarks,
        BigDecimal weightage,
        LocalDate conductedOn,
        List<OutcomeMappingResponse> outcomes,
        int gradedCount) {
}
