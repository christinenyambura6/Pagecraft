package com.pagecraft.service;

import com.pagecraft.dto.WorkspaceView;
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

    @InjectMocks
    private WorkspaceService workspaceService;

    private Workspace workspace;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
        ReflectionTestUtils.setField(workspace, "id", 1L);
        workspace.setName("Cybersecurity");
        workspace.setDescription("Security learning notes");
    }

    @Test
    void findAllShouldReturnWorkspaceViews() {
        when(workspaceRepository.findAll()).thenReturn(List.of(workspace));
        when(pageRepository.countByWorkspaceId(1L)).thenReturn(2L);

        List<WorkspaceView> result = workspaceService.findAll();

        assertEquals(1, result.size());
        assertEquals("Cybersecurity", result.get(0).name());
        assertEquals(2L, result.get(0).pageCount());

        verify(workspaceRepository).findAll();
        verify(pageRepository).countByWorkspaceId(1L);
    }

    @Test
    void findByIdShouldReturnWorkspaceView() {
        when(workspaceRepository.findById(1L))
                .thenReturn(Optional.of(workspace));
        when(pageRepository.countByWorkspaceId(1L)).thenReturn(3L);

        WorkspaceView result = workspaceService.findById(1L);

        assertEquals(1L, result.id());
        assertEquals("Cybersecurity", result.name());
        assertEquals("Security learning notes", result.description());
        assertEquals(3L, result.pageCount());
    }

    @Test
    void findByIdShouldThrowWhenWorkspaceDoesNotExist() {
        when(workspaceRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> workspaceService.findById(99L)
        );

        verify(pageRepository, never()).countByWorkspaceId(anyLong());
    }

    @Test
    void createShouldSaveWorkspaceWithTrimmedName() {
        when(workspaceRepository.save(any(Workspace.class)))
                .thenAnswer(invocation -> {
                    Workspace saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 1L);
                    return saved;
                });
        when(pageRepository.countByWorkspaceId(1L)).thenReturn(0L);

        WorkspaceView result = workspaceService.create(
                "  Cybersecurity  ",
                "Security learning notes"
        );

        assertEquals("Cybersecurity", result.name());
        assertEquals("Security learning notes", result.description());
        assertEquals(0L, result.pageCount());

        verify(workspaceRepository).save(any(Workspace.class));
    }

    @Test
    void createShouldRejectNullName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workspaceService.create(null, "Description")
        );

        verify(workspaceRepository, never()).save(any());
    }

    @Test
    void createShouldRejectBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workspaceService.create("   ", "Description")
        );

        verify(workspaceRepository, never()).save(any());
    }

    @Test
    void updateShouldModifyExistingWorkspace() {
        when(workspaceRepository.findById(1L))
                .thenReturn(Optional.of(workspace));
        when(workspaceRepository.save(workspace))
                .thenReturn(workspace);
        when(pageRepository.countByWorkspaceId(1L)).thenReturn(1L);

        WorkspaceView result = workspaceService.update(
                1L,
                "  Updated Workspace  ",
                "Updated description"
        );

        assertEquals("Updated Workspace", result.name());
        assertEquals("Updated description", result.description());

        verify(workspaceRepository).save(workspace);
    }

    @Test
    void updateShouldRejectBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workspaceService.update(1L, " ", "Description")
        );

        verify(workspaceRepository, never()).save(any());
    }

    @Test
    void updateShouldThrowWhenWorkspaceDoesNotExist() {
        when(workspaceRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> workspaceService.update(99L, "Updated", "Description")
        );

        verify(workspaceRepository, never()).save(any());
    }

    @Test
    void deleteShouldRemoveExistingWorkspace() {
        when(workspaceRepository.findById(1L))
                .thenReturn(Optional.of(workspace));

        workspaceService.delete(1L);

        verify(workspaceRepository).delete(workspace);
    }

    @Test
    void deleteShouldThrowWhenWorkspaceDoesNotExist() {
        when(workspaceRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> workspaceService.delete(99L)
        );

        verify(workspaceRepository, never()).delete(any());
    }
}
