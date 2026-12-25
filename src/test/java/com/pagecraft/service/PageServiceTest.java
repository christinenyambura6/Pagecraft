package com.pagecraft.service;

import com.pagecraft.dto.PageView;
import com.pagecraft.entity.Page;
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
class PageServiceTest {

    @Mock
    private PageRepository pageRepository;

    @Mock
    private WorkspaceRepository workspaceRepository;

    @InjectMocks
    private PageService pageService;

    private Workspace workspace;
    private Page page;

    @BeforeEach
    void setUp() {
        workspace = new Workspace();
        ReflectionTestUtils.setField(workspace, "id", 1L);
        workspace.setName("Cybersecurity");

        page = new Page();
        ReflectionTestUtils.setField(page, "id", 10L);
        page.setWorkspace(workspace);
        page.setTitle("Introduction to Cybersecurity");
        page.setContent("Cybersecurity learning notes.");
    }

    private void givenOwnedWorkspace(Long workspaceId, Long ownerId) {
        when(workspaceRepository.findByIdAndOwnerId(workspaceId, ownerId))
                .thenReturn(Optional.of(workspace));
    }

    @Test
    void findByWorkspaceIdShouldReturnPagesForOwnedWorkspace() {
        givenOwnedWorkspace(1L, 7L);
        when(pageRepository.findByWorkspaceId(1L))
                .thenReturn(List.of(page));

        List<PageView> result = pageService.findByWorkspaceId(1L, 7L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).id());
        assertEquals(1L, result.get(0).workspaceId());
    }

    @Test
    void findByWorkspaceIdShouldRejectAnotherOwnersWorkspace() {
        when(workspaceRepository.findByIdAndOwnerId(1L, 8L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.findByWorkspaceId(1L, 8L)
        );

        verify(pageRepository, never()).findByWorkspaceId(anyLong());
    }

    @Test
    void searchShouldReturnMatchingPagesWithinOwnedWorkspace() {
        givenOwnedWorkspace(1L, 7L);
        when(pageRepository.searchByWorkspaceId(1L, "security"))
                .thenReturn(List.of(page));

        List<PageView> result =
                pageService.searchByWorkspaceId(1L, 7L, "  security  ");

        assertEquals(1, result.size());
        assertEquals("Introduction to Cybersecurity", result.get(0).title());
        verify(pageRepository).searchByWorkspaceId(1L, "security");
    }

    @Test
    void blankSearchShouldReturnAllPages() {
        givenOwnedWorkspace(1L, 7L);
        when(pageRepository.findByWorkspaceId(1L))
                .thenReturn(List.of(page));

        List<PageView> result =
                pageService.searchByWorkspaceId(1L, 7L, "  ");

        assertEquals(1, result.size());
        verify(pageRepository).findByWorkspaceId(1L);
        verify(pageRepository, never())
                .searchByWorkspaceId(anyLong(), anyString());
    }

    @Test
    void findByIdShouldReturnPageInOwnedWorkspace() {
        givenOwnedWorkspace(1L, 7L);
        when(pageRepository.findById(10L)).thenReturn(Optional.of(page));

        PageView result = pageService.findById(1L, 10L, 7L);

        assertEquals(10L, result.id());
        assertEquals(1L, result.workspaceId());
        assertEquals("Introduction to Cybersecurity", result.title());
    }

    @Test
    void findByIdShouldRejectAnotherOwnersWorkspaceBeforeReadingPage() {
        when(workspaceRepository.findByIdAndOwnerId(1L, 8L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.findById(1L, 10L, 8L)
        );

        verify(pageRepository, never()).findById(anyLong());
    }

    @Test
    void findByIdShouldRejectPageFromDifferentWorkspace() {
        Workspace requestedWorkspace = new Workspace();
        ReflectionTestUtils.setField(requestedWorkspace, "id", 2L);

        when(workspaceRepository.findByIdAndOwnerId(2L, 7L))
                .thenReturn(Optional.of(requestedWorkspace));
        when(pageRepository.findById(10L)).thenReturn(Optional.of(page));

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.findById(2L, 10L, 7L)
        );
    }

    @Test
    void createShouldSavePageWithSanitizedContent() {
        givenOwnedWorkspace(1L, 7L);
        when(pageRepository.save(any(Page.class)))
                .thenAnswer(invocation -> {
                    Page saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 11L);
                    return saved;
                });

        PageView result = pageService.create(
                1L, 7L, "  SOC Analyst Roadmap  ",
                "<p>Safe</p><script>alert('xss')</script>"
        );

        assertEquals(11L, result.id());
        assertEquals("SOC Analyst Roadmap", result.title());
        assertTrue(result.content().contains("<p>Safe</p>"));
        assertFalse(result.content().contains("<script"));
        assertFalse(result.content().contains("alert"));
    }

    @Test
    void createShouldRejectAnotherOwnersWorkspace() {
        when(workspaceRepository.findByIdAndOwnerId(1L, 8L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.create(1L, 8L, "New Page", "Content")
        );

        verify(pageRepository, never()).save(any());
    }

    @Test
    void createShouldRejectBlankTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> pageService.create(1L, 7L, " ", "Content")
        );

        verify(workspaceRepository, never())
                .findByIdAndOwnerId(anyLong(), anyLong());
        verify(pageRepository, never()).save(any());
    }

    @Test
    void updateShouldModifyPageInOwnedWorkspace() {
        givenOwnedWorkspace(1L, 7L);
        when(pageRepository.findById(10L)).thenReturn(Optional.of(page));
        when(pageRepository.save(page)).thenReturn(page);

        PageView result = pageService.update(
                1L, 10L, 7L, "Updated Page", "Updated content."
        );

        assertEquals("Updated Page", result.title());
        assertEquals("Updated content.", result.content());
        verify(pageRepository).save(page);
    }

    @Test
    void updateShouldRejectAnotherOwnersWorkspace() {
        when(workspaceRepository.findByIdAndOwnerId(1L, 8L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.update(
                        1L, 10L, 8L, "Updated", "Content"
                )
        );

        verify(pageRepository, never()).save(any());
    }

    @Test
    void deleteShouldRemovePageInOwnedWorkspace() {
        givenOwnedWorkspace(1L, 7L);
        when(pageRepository.findById(10L)).thenReturn(Optional.of(page));

        pageService.delete(1L, 10L, 7L);

        verify(pageRepository).delete(page);
    }

    @Test
    void deleteShouldRejectAnotherOwnersWorkspace() {
        when(workspaceRepository.findByIdAndOwnerId(1L, 8L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.delete(1L, 10L, 8L)
        );

        verify(pageRepository, never()).delete(any());
    }

    @Test
    void createAndUpdateShouldRejectNullTitles() {
        assertThrows(
                IllegalArgumentException.class,
                () -> pageService.create(1L, 7L, null, "Content")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> pageService.update(
                        1L, 10L, 7L, null, "Content"
                )
        );

        verify(workspaceRepository, never())
                .findByIdAndOwnerId(anyLong(), anyLong());
        verify(pageRepository, never()).save(any());
    }

    @Test
    void findByIdShouldRejectMissingPage() {
        givenOwnedWorkspace(1L, 7L);
        when(pageRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.findById(1L, 999L, 7L)
        );
    }


    @Test
    void nullSearchShouldReturnAllPages() {
        givenOwnedWorkspace(1L, 7L);
        when(pageRepository.findByWorkspaceId(1L))
                .thenReturn(List.of(page));

        List<PageView> result =
                pageService.searchByWorkspaceId(1L, 7L, null);

        assertEquals(1, result.size());
        verify(pageRepository).findByWorkspaceId(1L);
        verify(pageRepository, never())
                .searchByWorkspaceId(anyLong(), anyString());
    }

    @Test
    void updateShouldRejectBlankTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> pageService.update(
                        1L, 10L, 7L, "   ", "Content"
                )
        );

        verify(workspaceRepository, never())
                .findByIdAndOwnerId(anyLong(), anyLong());
        verify(pageRepository, never()).save(any());
    }
}
