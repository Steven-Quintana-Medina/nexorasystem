package com.stevenquintana.nexorasystem.domain.spi;

import com.stevenquintana.nexorasystem.domain.model.User;

import reactor.core.publisher.Mono;

public interface UserPersistencePort {
    Mono<Void> save(User user);
    Mono<Boolean> existsByIdentificationNumberOrMail(String identificationNumber, String mail);
    Mono<User> getUserById(Long id);
}
