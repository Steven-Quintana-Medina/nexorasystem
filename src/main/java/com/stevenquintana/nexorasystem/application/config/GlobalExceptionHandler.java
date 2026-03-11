package com.stevenquintana.nexorasystem.application.config;

import com.stevenquintana.nexorasystem.domain.enums.TechnicalMessage;
import com.stevenquintana.nexorasystem.domain.exceptions.ProcessorException;
import com.stevenquintana.nexorasystem.infrastructure.entrypoints.dto.res.ApiErrorResponse;
import com.stevenquintana.nexorasystem.infrastructure.entrypoints.util.Keys;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webflux.autoconfigure.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.webflux.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

@Component
@Order(-2)
public class GlobalExceptionHandler extends AbstractErrorWebExceptionHandler {

    public GlobalExceptionHandler(ErrorAttributes errorAttributes,
                                  WebProperties webProperties,
                                  ApplicationContext applicationContext,
                                  ServerCodecConfigurer serverCodecConfigurer) {
        super(errorAttributes, webProperties.getResources(), applicationContext);
        super.setMessageWriters(serverCodecConfigurer.getWriters());
        super.setMessageReaders(serverCodecConfigurer.getReaders());
    }

    @Override
    protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {
        return RouterFunctions.route(RequestPredicates.all(), this::renderErrorResponse);
    }

    private Mono<ServerResponse> renderErrorResponse(ServerRequest request) {
        Throwable error = super.getError(request);

        ApiErrorResponse errorResponse;
        int statusCode;

        if (error instanceof ProcessorException) {
            ProcessorException processorException = (ProcessorException) error;
            TechnicalMessage responseMessage = processorException.getResponseMessage();

            errorResponse = ApiErrorResponse.builder()
                    .code(responseMessage.getCode())
                    .message(responseMessage.getMessage())
                    .date(LocalDateTime.now())
                    .errors(Collections.singletonList(
                            ApiErrorResponse.ErrorDetail.builder()
                                    .code(responseMessage.getCode())
                                    .message(responseMessage.getMessage())
                                    .param(responseMessage.getParam())
                                    .build()
                    ))
                    .build();

            statusCode = responseMessage.getHttpStatus();
        } else {
            errorResponse = ApiErrorResponse.builder()
                    .code("SYS500")
                    .message("Internal server error")
                    .date(LocalDateTime.now())
                    .errors(Collections.singletonList(
                            ApiErrorResponse.ErrorDetail.builder()
                                    .code("SYS500")
                                    .message(error.getMessage() != null ? error.getMessage() : "Unknown error")
                                    .param("error")
                                    .build()
                    ))
                    .build();

            statusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        }

        final ApiErrorResponse finalResponse = errorResponse;
        final int finalStatus = statusCode;

        return Mono.deferContextual(ctx -> {
            String messageId = ctx.getOrDefault(Keys.MESSAGE_ID, UUID.randomUUID().toString());
            return ServerResponse.status(finalStatus)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(finalResponse.toBuilder().identifier(messageId).build());
        });
    }
}
