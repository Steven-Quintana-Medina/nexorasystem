package com.stevenquintana.nexorasystem.domain.exceptions;

import com.stevenquintana.nexorasystem.domain.enums.TechnicalMessage;

public class BusinessException extends ProcessorException {

    public BusinessException(TechnicalMessage responseMessage) {
        super(responseMessage.getMessage(), responseMessage);
    }
}
