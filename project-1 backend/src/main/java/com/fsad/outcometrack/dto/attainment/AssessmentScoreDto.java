package com.fsad.outcometrack.dto.attainment;

import com.fsad.outcometrack.entity.enums.AssessmentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** One assessment from a student's point of view; marks/percentage are null when not graded yet. */
public record AssessmentScoreDto(
        Long assessmentId,
        String title,
        AssessmentType type,
        LocalDate conductedOn,
        BigDecimal maxMarks,
        BigDecimal weightage,
        BigDecimal marksObtained,
        Double percentage,
        Double classAverage,
        String remarks,
        List<String> outcomeCodes) {
}
