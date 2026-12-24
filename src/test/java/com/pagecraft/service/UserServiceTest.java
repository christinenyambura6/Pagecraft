package com.pagecraft.service;

import com.pagecraft.entity.AppUser;
import com.pagecraft.repository.AppUserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerShouldNormalizeEmailAndEncodePassword() {
        when(userRepository.existsByEmail("person@example.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("StrongPassword123!"))
                .thenReturn("bcrypt-hash");
        when(userRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppUser result = userService.register(
                "  Test Person  ",
                " Person@Example.com ",
                "StrongPassword123!"
        );

        assertEquals("Test Person", result.getDisplayName());
        assertEquals("person@example.com", result.getEmail());
        assertEquals("bcrypt-hash", result.getPasswordHash());

        verify(passwordEncoder).encode("StrongPassword123!");
        verify(userRepository).save(result);
    }

    @Test
    void registerShouldRejectNullDisplayName() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(
                        null, "person@example.com", "StrongPassword123!"
                )
        );

        assertEquals("Your name is required.", exception.getMessage());
        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void registerShouldRejectBlankDisplayName() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(
                        "   ", "person@example.com", "StrongPassword123!"
                )
        );

        assertEquals("Your name is required.", exception.getMessage());
        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void registerShouldRejectNullEmail() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(
                        "Test Person", null, "StrongPassword123!"
                )
        );

        assertEquals("Email is required.", exception.getMessage());
        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void registerShouldRejectBlankEmail() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(
                        "Test Person", "   ", "StrongPassword123!"
                )
        );

        assertEquals("Email is required.", exception.getMessage());
        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void registerShouldRejectNullPassword() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(
                        "Test Person", "person@example.com", null
                )
        );

        assertEquals(
                "Password must contain at least 12 characters.",
                exception.getMessage()
        );

        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void registerShouldRejectDuplicateEmail() {
        when(userRepository.existsByEmail("person@example.com"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(
                        "Test Person",
                        "PERSON@example.com",
                        "StrongPassword123!"
                )
        );

        assertEquals(
                "An account with that email already exists.",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void registerShouldAcceptPasswordAt72Utf8Bytes() {
        String password = "é".repeat(36);

        assertEquals(72, password.getBytes(StandardCharsets.UTF_8).length);

        when(userRepository.existsByEmail("person@example.com"))
                .thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn("bcrypt-hash");
        when(userRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppUser result = userService.register(
                "Test Person", "person@example.com", password
        );

        assertEquals("bcrypt-hash", result.getPasswordHash());
        verify(passwordEncoder).encode(password);
        verify(userRepository).save(result);
    }

    @Test
    void registerShouldRejectPasswordShorterThanTwelveCharacters() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(
                        "Test Person",
                        "person@example.com",
                        "Short123!"
                )
        );

        assertEquals(
                "Password must contain at least 12 characters.",
                exception.getMessage()
        );

        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void registerShouldRejectPasswordExceedingBcryptByteLimit() {
        String password = "é".repeat(37);

        assertEquals(37, password.length());
        assertEquals(
                74,
                password.getBytes(StandardCharsets.UTF_8).length
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(
                        "Test Person",
                        "person@example.com",
                        password
                )
        );

        assertEquals(
                "Password must not exceed 72 UTF-8 bytes.",
                exception.getMessage()
        );

        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void findByEmailShouldNormalizeEmailAndReturnUser() {
        AppUser user = new AppUser();

        when(userRepository.findByEmail("person@example.com"))
                .thenReturn(Optional.of(user));

        AppUser result = userService.findByEmail(" PERSON@Example.com ");

        assertSame(user, result);
        verify(userRepository).findByEmail("person@example.com");
    }

    @Test
    void findByEmailShouldRejectUnknownEmail() {
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> userService.findByEmail("unknown@example.com")
        );

        assertEquals("Account not found.", exception.getMessage());
        verify(userRepository).findByEmail("unknown@example.com");
    }

    @Test
    void getRequiredUserIdByEmailShouldReturnUserId() {
        AppUser user = mock(AppUser.class);

        when(userRepository.findByEmail("person@example.com"))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(42L);

        Long result = userService.getRequiredUserIdByEmail(
                " PERSON@Example.com "
        );

        assertEquals(42L, result);
        verify(userRepository).findByEmail("person@example.com");
        verify(user).getId();
    }

    @Test
    void getRequiredUserIdByEmailShouldRejectUnknownEmail() {
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> userService.getRequiredUserIdByEmail(
                        "unknown@example.com"
                )
        );

        assertEquals("Account not found.", exception.getMessage());
        verify(userRepository).findByEmail("unknown@example.com");
    }

    @Test
    void normalizeEmailShouldTrimAndLowercase() {
        assertEquals(
                "person@example.com",
                UserService.normalizeEmail("  PERSON@Example.COM ")
        );
    }

    @Test
    void normalizeEmailShouldHandleNull() {
        assertEquals("", UserService.normalizeEmail(null));
    }
}
