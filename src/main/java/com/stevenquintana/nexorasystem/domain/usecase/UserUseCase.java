package com.stevenquintana.nexorasystem.domain.usecase;

import com.stevenquintana.nexorasystem.domain.api.UserServicePort;
import com.stevenquintana.nexorasystem.domain.enums.TechnicalMessage;
import com.stevenquintana.nexorasystem.domain.exceptions.ProcessorException;
import com.stevenquintana.nexorasystem.domain.model.User;
import com.stevenquintana.nexorasystem.domain.spi.UserPersistencePort;

import reactor.core.publisher.Mono;

public class UserUseCase implements UserServicePort{

    private final UserPersistencePort userPersistencePort;

    public UserUseCase(UserPersistencePort userPersistencePort){
        this.userPersistencePort = userPersistencePort;
    }

    @Override
    public Mono<Void> save(User user) {
        return userPersistencePort.existsByIdentificationNumberOrMail(user.identificationNumber(), user.mail())
                .filter(exists -> !exists)
                .switchIfEmpty(Mono.error(new ProcessorException(TechnicalMessage.USER_ALREADY_EXISTS.getMessage(), TechnicalMessage.USER_ALREADY_EXISTS)))
                .flatMap(exists -> userPersistencePort.save(user));
    }

    @Override
    public Mono<User> getUserById(Long id) {
        return userPersistencePort.getUserById(id)
                .switchIfEmpty(Mono.error(new ProcessorException(TechnicalMessage.USER_NOT_FOUND.getMessage(), TechnicalMessage.USER_NOT_FOUND)));
    }
    
}
