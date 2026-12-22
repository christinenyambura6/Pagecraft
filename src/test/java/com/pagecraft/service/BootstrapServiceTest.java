package com.pagecraft.service;

import com.pagecraft.entity.AppUser;
import com.pagecraft.entity.Workspace;
import com.pagecraft.repository.AppUserRepository;
import com.pagecraft.repository.WorkspaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BootstrapServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private BootstrapService bootstrapService;

    private AppUser existingUser;
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        existingUser = new AppUser();
        ReflectionTestUtils.setField(existingUser, "id", 1L);
        existingUser.setEmail("owner@example.com");
        existingUser.setPasswordHash("existing-password-hash");

        workspace = new Workspace();
        ReflectionTestUtils.setField(workspace, "id", 10L);
        workspace.setName("Substack");
    }

    @Test
    void initializeShouldCreateUserAndAssignUnownedWorkspaces() {
        when(workspaceRepository.countByOwnerIsNull()).thenReturn(1L);
        when(userRepository.findByEmail("owner@example.com"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("strong-bootstrap-password"))
                .thenReturn("encoded-password");
        when(userRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> {
                    AppUser saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 1L);
                    return saved;
                });
        when(workspaceRepository.findAllByOwnerIsNull())
                .thenReturn(List.of(workspace));

        bootstrapService.initialize(
                " OWNER@example.com ",
                "strong-bootstrap-password"
        );

        verify(userRepository).save(argThat(user ->
                user.getEmail().equals("owner@example.com")
                        && user.getPasswordHash().equals("encoded-password")
        ));

        assertNotNull(workspace.getOwner());
        assertEquals(1L, workspace.getOwner().getId());

        verify(workspaceRepository).flush();
    }

    @Test
    void initializeShouldReuseExistingUserWithoutChangingPassword() {
        when(workspaceRepository.countByOwnerIsNull()).thenReturn(1L);
        when(userRepository.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(existingUser));
        when(workspaceRepository.findAllByOwnerIsNull())
                .thenReturn(List.of(workspace));

        bootstrapService.initialize(
                "owner@example.com",
                "new-bootstrap-password"
        );

        assertSame(existingUser, workspace.getOwner());
        assertEquals(
                "existing-password-hash",
                existingUser.getPasswordHash()
        );

        verify(userRepository, never()).save(any(AppUser.class));
        verify(passwordEncoder, never()).encode(anyString());
        verify(workspaceRepository).flush();
    }

    @Test
    void initializeShouldRejectMissingCredentialsWhenWorkspacesAreUnowned() {
        when(workspaceRepository.countByOwnerIsNull()).thenReturn(1L);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> bootstrapService.initialize("", "")
        );

        assertTrue(exception.getMessage().contains(
                "Existing workspaces need an owner"
        ));

        verify(userRepository, never()).save(any());
        verify(workspaceRepository, never()).flush();
    }

    @Test
    void initializeShouldRejectIncompleteCredentials() {
        when(workspaceRepository.countByOwnerIsNull()).thenReturn(0L);

        assertThrows(
                IllegalStateException.class,
                () -> bootstrapService.initialize(
                        "owner@example.com",
                        ""
                )
        );

        assertThrows(
                IllegalStateException.class,
                () -> bootstrapService.initialize(
                        "",
                        "strong-bootstrap-password"
                )
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void initializeShouldDoNothingWhenNoWorkspacesOrCredentialsExist() {
        when(workspaceRepository.countByOwnerIsNull()).thenReturn(0L);

        assertDoesNotThrow(
                () -> bootstrapService.initialize("", "")
        );

        verify(userRepository, never()).findByEmail(anyString());
        verify(userRepository, never()).save(any());
        verify(workspaceRepository, never()).findAllByOwnerIsNull();
        verify(workspaceRepository, never()).flush();
    }

    @Test
    void initializeShouldAssignAllUnownedWorkspaces() {
        Workspace secondWorkspace = new Workspace();
        secondWorkspace.setName("Research");

        when(workspaceRepository.countByOwnerIsNull()).thenReturn(2L);
        when(userRepository.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(existingUser));
        when(workspaceRepository.findAllByOwnerIsNull())
                .thenReturn(List.of(workspace, secondWorkspace));

        bootstrapService.initialize(
                "owner@example.com",
                "strong-bootstrap-password"
        );

        assertSame(existingUser, workspace.getOwner());
        assertSame(existingUser, secondWorkspace.getOwner());

        verify(workspaceRepository).flush();
    }
}
