package com.stevenquintana.nexorasystem.domain.exceptions;

import com.stevenquintana.nexorasystem.domain.enums.TechnicalMessage;

public class ProcessorException extends RuntimeException {

    private final TechnicalMessage responseMessage;

    public ProcessorException(Throwable cause, TechnicalMessage message) {
        super(cause);
        responseMessage = message;
    }

    public ProcessorException(String message, TechnicalMessage responseMessage) {
        super(message);
        this.responseMessage = responseMessage;
    }

    public TechnicalMessage getResponseMessage() {
        return responseMessage;
    }
}
