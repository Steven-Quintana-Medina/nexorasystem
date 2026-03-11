package com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.entity.UserEntity;

import reactor.core.publisher.Mono;

public interface IUserRepository extends ReactiveCrudRepository<UserEntity, Long> {
    Mono<UserEntity> findByIdentificationNumberOrMail(String identificationNumber, String mail);
}
