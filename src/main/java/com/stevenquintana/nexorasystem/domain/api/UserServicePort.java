package com.stevenquintana.nexorasystem.domain.api;

import com.stevenquintana.nexorasystem.domain.model.User;

import reactor.core.publisher.Mono;

public interface UserServicePort {
    Mono<Void> save(User user);
    Mono<User> getUserById(Long id);
}