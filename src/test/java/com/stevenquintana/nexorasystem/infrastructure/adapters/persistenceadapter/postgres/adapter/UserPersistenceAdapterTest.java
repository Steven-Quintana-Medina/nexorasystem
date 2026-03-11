package com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.adapter;

import com.stevenquintana.nexorasystem.domain.model.User;
import com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.entity.UserEntity;
import com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.mapper.UserEntityMapper;
import com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserPersistenceAdapterTest {

    @Mock
    private IUserRepository userRepository;

    @Mock
    private UserEntityMapper userEntityMapper;

    @InjectMocks
    private UserPersistenceAdapter userPersistenceAdapter;

    private User user;
    private UserEntity userEntity;

    @BeforeEach
    void setUp() {
        user = new User(1L, "123456789", "John Doe", "john@example.com");
        userEntity = new UserEntity(1L, "123456789", "John Doe", "john@example.com");
    }

    // ===================== save() =====================

    @Test
    void save_whenValidUser_shouldPersistSuccessfully() {
        // Arrange
        when(userEntityMapper.toEntity(any(User.class))).thenReturn(userEntity);
        when(userRepository.save(any(UserEntity.class))).thenReturn(Mono.just(userEntity));

        // Act & Assert
        StepVerifier.create(userPersistenceAdapter.save(user))
                .verifyComplete();
    }

    @Test
    void save_whenRepositoryFails_shouldPropagateError() {
        // Arrange
        when(userEntityMapper.toEntity(any(User.class))).thenReturn(userEntity);
        when(userRepository.save(any(UserEntity.class)))
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        // Act & Assert
        StepVerifier.create(userPersistenceAdapter.save(user))
                .expectErrorMessage("DB error")
                .verify();
    }

    // ===================== existsByIdentificationNumberOrMail() =====================

    @Test
    void existsByIdentificationNumberOrMail_whenUserExists_shouldReturnTrue() {
        // Arrange
        when(userRepository.findByIdentificationNumberOrMail(anyString(), anyString()))
                .thenReturn(Mono.just(userEntity));

        // Act & Assert
        StepVerifier.create(userPersistenceAdapter.existsByIdentificationNumberOrMail("123456789", "john@example.com"))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void existsByIdentificationNumberOrMail_whenUserNotExists_shouldReturnFalse() {
        // Arrange
        when(userRepository.findByIdentificationNumberOrMail(anyString(), anyString()))
                .thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(userPersistenceAdapter.existsByIdentificationNumberOrMail("999", "notfound@example.com"))
                .expectNext(false)
                .verifyComplete();
    }

    // ===================== getUserById() =====================

    @Test
    void getUserById_whenUserExists_shouldReturnMappedUser() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Mono.just(userEntity));
        when(userEntityMapper.toModel(any(UserEntity.class))).thenReturn(user);

        // Act & Assert
        StepVerifier.create(userPersistenceAdapter.getUserById(1L))
                .expectNextMatches(result ->
                        result.id().equals(1L) &&
                        result.identificationNumber().equals("123456789") &&
                        result.mail().equals("john@example.com")
                )
                .verifyComplete();
    }

    @Test
    void getUserById_whenUserNotFound_shouldReturnEmpty() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(userPersistenceAdapter.getUserById(99L))
                .verifyComplete();
    }

    @Test
    void getUserById_whenRepositoryFails_shouldPropagateError() {
        // Arrange
        when(userRepository.findById(1L))
                .thenReturn(Mono.error(new RuntimeException("Connection timeout")));

        // Act & Assert
        StepVerifier.create(userPersistenceAdapter.getUserById(1L))
                .expectErrorMessage("Connection timeout")
                .verify();
    }
}
