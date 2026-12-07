package com.fsad.outcometrack.dto.score;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ScoreEntryRequest(
        @NotNull Long studentId,
        @NotNull @DecimalMin("0") BigDecimal marksObtained,
        @Size(max = 500) String remarks) {
}
