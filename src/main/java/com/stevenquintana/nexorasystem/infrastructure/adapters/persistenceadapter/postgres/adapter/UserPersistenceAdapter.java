package com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.adapter;

import com.stevenquintana.nexorasystem.domain.model.User;
import com.stevenquintana.nexorasystem.domain.spi.UserPersistencePort;
import com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.mapper.UserEntityMapper;
import com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.repository.IUserRepository;
import com.stevenquintana.nexorasystem.infrastructure.entrypoints.util.Keys;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@AllArgsConstructor
public class UserPersistenceAdapter implements UserPersistencePort {
    private final IUserRepository userRepository;
    private final UserEntityMapper userEntityMapper;

    @Override
    public Mono<Void> save(User user) {
        return Mono.deferContextual(ctx -> {
            String messageId = ctx.getOrDefault(Keys.MESSAGE_ID, "unknown");
            log.info("[{}] - Persisting user to database", messageId);
            return userRepository.save(userEntityMapper.toEntity(user))
                    .doOnSuccess(e -> log.info("[{}] - User persisted successfully", messageId))
                    .then();
        });
    }

    @Override
    public Mono<Boolean> existsByIdentificationNumberOrMail(String identificationNumber, String mail) {
        return Mono.deferContextual(ctx -> {
            String messageId = ctx.getOrDefault(Keys.MESSAGE_ID, "unknown");
            log.info("[{}] - Checking if user exists by identificationNumber or mail", messageId);
            return userRepository.findByIdentificationNumberOrMail(identificationNumber, mail)
                    .map(entity -> true)
                    .defaultIfEmpty(false);
        });
    }

    @Override
    public Mono<User> getUserById(Long id) {
        return Mono.deferContextual(ctx -> {
            String messageId = ctx.getOrDefault(Keys.MESSAGE_ID, "unknown");
            log.info("[{}] - Fetching user by id: {}", messageId, id);
            return userRepository.findById(id)
                    .map(userEntityMapper::toModel);
        });
    }
}
