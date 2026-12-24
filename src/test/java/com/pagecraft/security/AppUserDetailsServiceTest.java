package com.pagecraft.security;

import com.pagecraft.entity.AppUser;
import com.pagecraft.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppUserDetailsServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private AppUserDetailsService appUserDetailsService;

    @Test
    void loadUserByUsernameShouldReturnUserDetails() {
        AppUser user = new AppUser();
        user.setEmail("person@example.com");
        user.setPasswordHash("bcrypt-hash");

        when(userRepository.findByEmail("person@example.com"))
                .thenReturn(Optional.of(user));

        UserDetails result = appUserDetailsService
                .loadUserByUsername("person@example.com");

        assertEquals("person@example.com", result.getUsername());
        assertEquals("bcrypt-hash", result.getPassword());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_USER")));

        verify(userRepository).findByEmail("person@example.com");
    }

    @Test
    void loadUserByUsernameShouldNormalizeEmail() {
        AppUser user = new AppUser();
        user.setEmail("person@example.com");
        user.setPasswordHash("bcrypt-hash");

        when(userRepository.findByEmail("person@example.com"))
                .thenReturn(Optional.of(user));

        UserDetails result = appUserDetailsService
                .loadUserByUsername("  PERSON@Example.com  ");

        assertEquals("person@example.com", result.getUsername());

        verify(userRepository).findByEmail("person@example.com");
    }

    @Test
    void loadUserByUsernameShouldRejectUnknownEmail() {
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> appUserDetailsService
                        .loadUserByUsername("unknown@example.com")
        );

        assertEquals(
                "Invalid email or password.",
                exception.getMessage()
        );

        verify(userRepository).findByEmail("unknown@example.com");
    }
}
