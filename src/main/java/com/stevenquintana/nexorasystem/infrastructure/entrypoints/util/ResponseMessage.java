package com.stevenquintana.nexorasystem.infrastructure.entrypoints.util;

import lombok.Getter;

@Getter
public enum ResponseMessage {
    USER_CREATED("User created successfully"),
    OPERATION_SUCCESS("Operation completed successfully");

    private final String message;

    ResponseMessage(String message) {
        this.message = message;
    }
}
