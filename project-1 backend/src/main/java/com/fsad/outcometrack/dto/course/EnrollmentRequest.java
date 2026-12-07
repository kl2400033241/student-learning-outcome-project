package com.fsad.outcometrack.dto.course;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record EnrollmentRequest(@NotEmpty List<@NotNull Long> studentIds) {
}
