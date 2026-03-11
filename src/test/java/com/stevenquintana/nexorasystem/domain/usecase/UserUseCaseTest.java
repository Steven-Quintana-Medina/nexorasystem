package com.stevenquintana.nexorasystem.domain.usecase;

import com.stevenquintana.nexorasystem.domain.enums.TechnicalMessage;
import com.stevenquintana.nexorasystem.domain.exceptions.ProcessorException;
import com.stevenquintana.nexorasystem.domain.model.User;
import com.stevenquintana.nexorasystem.domain.spi.UserPersistencePort;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserUseCaseTest {

    @Mock
    private UserPersistencePort userPersistencePort;

    @InjectMocks
    private UserUseCase userUseCase;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(1L, "123456789", "John Doe", "john@example.com");
    }

    // ===================== save() =====================

    @Test
    void save_whenUserDoesNotExist_shouldSaveSuccessfully() {
        // Arrange
        when(userPersistencePort.existsByIdentificationNumberOrMail(anyString(), anyString()))
                .thenReturn(Mono.just(false));
        when(userPersistencePort.save(any(User.class)))
                .thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(userUseCase.save(user))
                .verifyComplete();

        verify(userPersistencePort).save(user);
    }

    @Test
    void save_whenUserAlreadyExists_shouldThrowProcessorException() {
        // Arrange
        when(userPersistencePort.existsByIdentificationNumberOrMail(anyString(), anyString()))
                .thenReturn(Mono.just(true));

        // Act & Assert
        StepVerifier.create(userUseCase.save(user))
                .expectErrorMatches(error ->
                        error instanceof ProcessorException &&
                        ((ProcessorException) error).getResponseMessage() == TechnicalMessage.USER_ALREADY_EXISTS
                )
                .verify();

        verify(userPersistencePort, never()).save(any());
    }

    @Test
    void save_whenPersistenceFails_shouldPropagateError() {
        // Arrange
        when(userPersistencePort.existsByIdentificationNumberOrMail(anyString(), anyString()))
                .thenReturn(Mono.just(false));
        when(userPersistencePort.save(any(User.class)))
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        // Act & Assert
        StepVerifier.create(userUseCase.save(user))
                .expectErrorMessage("DB error")
                .verify();
    }

    // ===================== getUserById() =====================

    @Test
    void getUserById_whenUserExists_shouldReturnUser() {
        // Arrange
        when(userPersistencePort.getUserById(1L))
                .thenReturn(Mono.just(user));

        // Act & Assert
        StepVerifier.create(userUseCase.getUserById(1L))
                .expectNextMatches(result ->
                        result.id().equals(1L) &&
                        result.identificationNumber().equals("123456789") &&
                        result.mail().equals("john@example.com")
                )
                .verifyComplete();
    }

    @Test
    void getUserById_whenUserNotFound_shouldThrowProcessorException() {
        // Arrange
        when(userPersistencePort.getUserById(99L))
                .thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(userUseCase.getUserById(99L))
                .expectErrorMatches(error ->
                        error instanceof ProcessorException &&
                        ((ProcessorException) error).getResponseMessage() == TechnicalMessage.USER_NOT_FOUND
                )
                .verify();
    }

    @Test
    void getUserById_whenPersistenceFails_shouldPropagateError() {
        // Arrange
        when(userPersistencePort.getUserById(1L))
                .thenReturn(Mono.error(new RuntimeException("DB connection lost")));

        // Act & Assert
        StepVerifier.create(userUseCase.getUserById(1L))
                .expectErrorMessage("DB connection lost")
                .verify();
    }
}
