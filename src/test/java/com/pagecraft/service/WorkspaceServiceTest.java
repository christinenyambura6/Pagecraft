package com.pagecraft.service;

import com.pagecraft.dto.WorkspaceView;
import com.pagecraft.entity.AppUser;
import com.pagecraft.entity.Workspace;
import com.pagecraft.repository.PageRepository;
import com.pagecraft.repository.WorkspaceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkspaceServiceTest {

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private PageRepository pageRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private WorkspaceService workspaceService;

    private AppUser owner;
    private Workspace workspace;

    @BeforeEach
    void setUp() {
        owner = new AppUser();
        ReflectionTestUtils.setField(owner, "id", 1L);

        workspace = new Workspace();
        ReflectionTestUtils.setField(workspace, "id", 10L);
        workspace.setOwner(owner);
        workspace.setName("Cybersecurity");
        workspace.setDescription("Security learning notes");
    }

    @Test
    void findAllShouldReturnOnlyOwnersWorkspaces() {
        when(workspaceRepository.findAllByOwnerId(1L))
                .thenReturn(List.of(workspace));
        when(pageRepository.countByWorkspaceId(10L)).thenReturn(2L);

        List<WorkspaceView> result = workspaceService.findAll(1L);

        assertEquals(1, result.size());
        assertEquals("Cybersecurity", result.get(0).name());
        assertEquals(2L, result.get(0).pageCount());

        verify(workspaceRepository).findAllByOwnerId(1L);
        verify(workspaceRepository, never()).findAll();
    }

    @Test
    void findByIdShouldReturnOwnedWorkspace() {
        when(workspaceRepository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.of(workspace));
        when(pageRepository.countByWorkspaceId(10L)).thenReturn(3L);

        WorkspaceView result = workspaceService.findById(10L, 1L);

        assertEquals(10L, result.id());
        assertEquals("Cybersecurity", result.name());
        assertEquals(3L, result.pageCount());
    }

    @Test
    void findByIdShouldRejectAnotherOwnersWorkspace() {
        when(workspaceRepository.findByIdAndOwnerId(10L, 2L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> workspaceService.findById(10L, 2L)
        );

        verify(pageRepository, never()).countByWorkspaceId(anyLong());
    }

    @Test
    void createShouldAssignOwnerAndTrimName() {
        when(userService.findById(1L)).thenReturn(owner);
        when(workspaceRepository.save(any(Workspace.class)))
                .thenAnswer(invocation -> {
                    Workspace saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 11L);
                    return saved;
                });
        when(pageRepository.countByWorkspaceId(11L)).thenReturn(0L);

        WorkspaceView result = workspaceService.create(
                1L, "  Cybersecurity  ", "Security learning notes"
        );

        assertEquals("Cybersecurity", result.name());
        assertEquals("Security learning notes", result.description());

        verify(userService).findById(1L);
        verify(workspaceRepository).save(argThat(saved ->
                saved.getOwner() == owner
                        && saved.getName().equals("Cybersecurity")
        ));
    }

    @Test
    void createShouldRejectBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workspaceService.create(1L, "   ", "Description")
        );

        verify(userService, never()).findById(anyLong());
        verify(workspaceRepository, never()).save(any());
    }

    @Test
    void updateShouldModifyOnlyOwnedWorkspace() {
        when(workspaceRepository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.of(workspace));
        when(workspaceRepository.save(workspace)).thenReturn(workspace);
        when(pageRepository.countByWorkspaceId(10L)).thenReturn(1L);

        WorkspaceView result = workspaceService.update(
                10L, 1L, "  Updated Workspace  ", "Updated description"
        );

        assertEquals("Updated Workspace", result.name());
        assertEquals("Updated description", result.description());
        verify(workspaceRepository).save(workspace);
    }

    @Test
    void updateShouldRejectAnotherOwnersWorkspace() {
        when(workspaceRepository.findByIdAndOwnerId(10L, 2L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> workspaceService.update(
                        10L, 2L, "Updated", "Description"
                )
        );

        verify(workspaceRepository, never()).save(any());
    }

    @Test
    void deleteShouldRemoveOnlyOwnedWorkspace() {
        when(workspaceRepository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.of(workspace));

        workspaceService.delete(10L, 1L);

        verify(workspaceRepository).delete(workspace);
    }

    @Test
    void deleteShouldRejectAnotherOwnersWorkspace() {
        when(workspaceRepository.findByIdAndOwnerId(10L, 2L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> workspaceService.delete(10L, 2L)
        );

        verify(workspaceRepository, never()).delete(any());
    }

    @Test
    void createAndUpdateShouldRejectNullNames() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workspaceService.create(1L, null, "Description")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> workspaceService.update(
                        10L, 1L, null, "Description"
                )
        );

        verify(userService, never()).findById(anyLong());
        verify(workspaceRepository, never()).save(any());
        verify(workspaceRepository, never())
                .findByIdAndOwnerId(anyLong(), anyLong());
    }


    @Test
    void updateShouldRejectBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workspaceService.update(
                        10L, 1L, "   ", "Description"
                )
        );

        verify(workspaceRepository, never())
                .findByIdAndOwnerId(anyLong(), anyLong());
        verify(workspaceRepository, never()).save(any());
    }
}
