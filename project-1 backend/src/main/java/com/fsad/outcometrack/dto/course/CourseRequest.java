package com.fsad.outcometrack.dto.course;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * {@code teacherId} is only honoured for admins; teachers always own the courses they create.
 * Threshold/target default to 60 / 70 when omitted.
 */
public record CourseRequest(
        @NotBlank @Size(max = 20) @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "letters, digits and dashes only") String code,
        @NotBlank @Size(max = 160) String title,
        @Size(max = 2000) String description,
        @Size(max = 40) String semester,
        @Min(0) @Max(20) Integer credits,
        @DecimalMin("1") @DecimalMax("100") BigDecimal attainmentThreshold,
        @DecimalMin("1") @DecimalMax("100") BigDecimal targetAttainment,
        Long teacherId) {
}
