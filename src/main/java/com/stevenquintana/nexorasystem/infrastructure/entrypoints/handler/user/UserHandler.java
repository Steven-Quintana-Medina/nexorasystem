package com.stevenquintana.nexorasystem.infrastructure.entrypoints.handler.user;

import com.stevenquintana.nexorasystem.domain.api.UserServicePort;
import com.stevenquintana.nexorasystem.domain.enums.TechnicalMessage;
import com.stevenquintana.nexorasystem.infrastructure.entrypoints.dto.req.UserReqDto;
import com.stevenquintana.nexorasystem.infrastructure.entrypoints.dto.res.ApiSuccessResponse;
import com.stevenquintana.nexorasystem.infrastructure.entrypoints.mapper.UserMapper;
import com.stevenquintana.nexorasystem.infrastructure.entrypoints.util.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserHandler {
    private final UserServicePort userServicePort;
    private final UserMapper userMapper;

    public Mono<ServerResponse> save(ServerRequest request) {
        return Mono.deferContextual(ctx -> {
            String messageId = ctx.getOrDefault(Keys.MESSAGE_ID, "unknown");
            log.info("[{}] - POST /user - Received save user request", messageId);

            return request.bodyToMono(UserReqDto.class)
                    .flatMap(userReqDto -> userServicePort.save(userMapper.toUser(userReqDto)))
                    .then(Mono.defer(() -> {
                        log.info("[{}] - POST /user - User saved successfully", messageId);
                        ApiSuccessResponse<Void> response = ApiSuccessResponse.<Void>builder()
                                .code(TechnicalMessage.USER_CREATED.getCode())
                                .message(TechnicalMessage.USER_CREATED.getMessage())
                                .identifier(messageId)
                                .build();
                        return ServerResponse.status(HttpStatus.CREATED)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(response);
                    }));
        });
    }

    public Mono<ServerResponse> getUserById(ServerRequest request) {
        return Mono.deferContextual(ctx -> {
            String messageId = ctx.getOrDefault(Keys.MESSAGE_ID, "unknown");
            Long id = Long.valueOf(request.pathVariable("id"));
            log.info("[{}] - GET /user/{} - Received get user request", messageId, id);

            return userServicePort.getUserById(id)
                    .flatMap(user -> {
                        log.info("[{}] - GET /user/{} - User found successfully", messageId, id);
                        ApiSuccessResponse<Object> response = ApiSuccessResponse.builder()
                                .code(TechnicalMessage.USER_FOUND.getCode())
                                .message(TechnicalMessage.USER_FOUND.getMessage())
                                .identifier(messageId)
                                .data(userMapper.toUserResDto(user))
                                .build();
                        return ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(response);
                    });
        });
    }
}
