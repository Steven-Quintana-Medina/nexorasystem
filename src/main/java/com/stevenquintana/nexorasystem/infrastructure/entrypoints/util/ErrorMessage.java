package com.stevenquintana.nexorasystem.infrastructure.entrypoints.util;

import lombok.Getter;

@Getter
public enum ErrorMessage {
    USER_NOT_FOUND("User not found"),
    USER_ALREADY_EXISTS("User already exists"),
    INVALID_REQUEST("Invalid request data"),
    INTERNAL_ERROR("Internal server error occurred"),
    DATABASE_ERROR("Database operation failed"),
    VALIDATION_ERROR("Validation failed");

    private final String message;

    ErrorMessage(String message) {
        this.message = message;
    }
}
