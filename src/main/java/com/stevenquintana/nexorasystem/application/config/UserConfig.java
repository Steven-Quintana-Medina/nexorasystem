package com.stevenquintana.nexorasystem.application.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.stevenquintana.nexorasystem.domain.api.UserServicePort;
import com.stevenquintana.nexorasystem.domain.spi.UserPersistencePort;
import com.stevenquintana.nexorasystem.domain.usecase.UserUseCase;
import com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.adapter.UserPersistenceAdapter;
import com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.mapper.UserEntityMapper;
import com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.repository.IUserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class UserConfig {
    @Bean
    public UserPersistencePort userPersistencePort(IUserRepository userRepository, UserEntityMapper userEntityMapper) {
        return new UserPersistenceAdapter(userRepository, userEntityMapper);
    }

    @Bean
    public UserServicePort userServicePort(UserPersistencePort userPersistencePort){
        return new UserUseCase(userPersistencePort);
    }
}
