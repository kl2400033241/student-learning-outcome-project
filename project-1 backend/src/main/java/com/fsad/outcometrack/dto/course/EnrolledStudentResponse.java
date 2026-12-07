package com.fsad.outcometrack.dto.course;

import java.time.Instant;

public record EnrolledStudentResponse(Long studentId, String fullName, String email, Instant enrolledAt) {
}
