package com.stevenquintana.nexorasystem.domain.enums;

public enum TechnicalMessage {
    // Success messages (2xx)
    USER_CREATED("USR201", "User created successfully", "userId", 201),
    USER_UPDATED("USR200", "User updated successfully", "userId", 200),
    USER_FOUND("USR200", "User found successfully", "userId", 200),
    
    // Client errors (4xx)
    USER_NOT_FOUND("USR404", "User not found", "userId", 404),
    USER_ALREADY_EXISTS("USR409", "User already exists", "user", 409),
    INVALID_REQUEST("VAL400", "Bad Request, please verify data", "request", 400),
    INVALID_PARAMETERS("VAL400", "Bad Parameters, please verify data", "parameters", 400),
    INVALID_MESSAGE_ID("VAL404", "Invalid Message ID, please verify", "messageId", 404),
    
    // Server errors (5xx)
    INTERNAL_ERROR("SYS500", "Something went wrong, please try again", "error", 500),
    UNSUPPORTED_OPERATION("SYS501", "Method not supported, please try again", "operation", 501),
    INTERNAL_ERROR_IN_ADAPTERS("ADP501", "Something went wrong in adapters, please try again", "adapter", 500);

    private final String code;
    private final String message;
    private final String param;
    private final int httpStatus;

    TechnicalMessage(String code, String message, String param, int httpStatus) {
        this.code = code;
        this.message = message;
        this.param = param;
        this.httpStatus = httpStatus;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public String getParam() {
        return param;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
