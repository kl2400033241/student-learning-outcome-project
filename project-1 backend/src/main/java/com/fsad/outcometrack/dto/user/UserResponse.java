package com.fsad.outcometrack.dto.user;

import com.fsad.outcometrack.entity.enums.Role;

import java.time.Instant;

public record UserResponse(Long id, String fullName, String email, Role role, boolean active, Instant createdAt) {
}
