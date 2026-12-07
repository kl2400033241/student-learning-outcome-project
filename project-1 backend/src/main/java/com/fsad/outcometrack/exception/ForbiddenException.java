package com.fsad.outcometrack.exception;

/** Thrown when an authenticated user tries to touch data they do not own (e.g. another teacher's course). */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
