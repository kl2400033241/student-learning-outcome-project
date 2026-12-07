package com.fsad.outcometrack.dto.assessment;

import com.fsad.outcometrack.entity.enums.AssessmentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** {@code outcomes} is optional on update: null keeps the existing mapping, a list replaces it. */
public record AssessmentRequest(
        @NotBlank @Size(max = 160) String title,
        @NotNull AssessmentType type,
        @NotNull @DecimalMin(value = "0", inclusive = false) @DecimalMax("10000") BigDecimal maxMarks,
        @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal weightage,
        LocalDate conductedOn,
        List<@Valid OutcomeMappingRequest> outcomes) {
}
