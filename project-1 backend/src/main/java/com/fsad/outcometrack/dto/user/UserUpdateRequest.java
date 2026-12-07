package com.fsad.outcometrack.dto.user;

import com.fsad.outcometrack.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** {@code password} is optional: leave blank to keep the current one. */
public record UserUpdateRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Email @Size(max = 160) String email,
        @NotNull Role role,
        @Size(max = 100) String password) {
}
