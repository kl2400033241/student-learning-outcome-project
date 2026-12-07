package com.fsad.outcometrack.dto.score;

import java.math.BigDecimal;
import java.time.Instant;

public record ScoreResponse(
        Long id,
        Long assessmentId,
        Long studentId,
        String studentName,
        BigDecimal marksObtained,
        Double percentage,
        String remarks,
        Instant gradedAt) {
}
