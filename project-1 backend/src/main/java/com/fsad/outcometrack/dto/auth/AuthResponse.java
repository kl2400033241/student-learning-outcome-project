package com.fsad.outcometrack.dto.auth;

import com.fsad.outcometrack.dto.user.UserResponse;

public record AuthResponse(String token, long expiresInMs, UserResponse user) {
}
