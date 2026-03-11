package com.stevenquintana.nexorasystem.domain.exceptions;

import com.stevenquintana.nexorasystem.domain.enums.TechnicalMessage;

public class TechnicalException extends ProcessorException {

    public TechnicalException(Throwable cause, TechnicalMessage responseMessage) {
        super(cause, responseMessage);
    }

    public TechnicalException(TechnicalMessage responseMessage) {
        super(responseMessage.getMessage(), responseMessage);
    }
}