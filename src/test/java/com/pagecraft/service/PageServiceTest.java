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

    @Test
    void findByWorkspaceIdShouldReturnPageViews() {
        when(workspaceRepository.findById(1L))
                .thenReturn(Optional.of(workspace));
        when(pageRepository.findByWorkspaceId(1L))
                .thenReturn(List.of(page));

        List<PageView> result = pageService.findByWorkspaceId(1L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).id());
        assertEquals(1L, result.get(0).workspaceId());
        assertEquals("Introduction to Cybersecurity", result.get(0).title());
    }

    @Test
    void findByWorkspaceIdShouldThrowWhenWorkspaceDoesNotExist() {
        when(workspaceRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.findByWorkspaceId(99L)
        );

        verify(pageRepository, never()).findByWorkspaceId(anyLong());
    }

    @Test
    void searchByWorkspaceIdShouldReturnMatchingPageViews() {
        when(workspaceRepository.findById(1L))
                .thenReturn(Optional.of(workspace));
        when(pageRepository.searchByWorkspaceId(1L, "security"))
                .thenReturn(List.of(page));

        List<PageView> result =
                pageService.searchByWorkspaceId(1L, "security");

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).id());
        assertEquals("Introduction to Cybersecurity", result.get(0).title());

        verify(pageRepository).searchByWorkspaceId(1L, "security");
    }

    @Test
    void searchByWorkspaceIdShouldTrimQuery() {
        when(workspaceRepository.findById(1L))
                .thenReturn(Optional.of(workspace));
        when(pageRepository.searchByWorkspaceId(1L, "security"))
                .thenReturn(List.of(page));

        pageService.searchByWorkspaceId(1L, "  security  ");

        verify(pageRepository).searchByWorkspaceId(1L, "security");
    }

    @Test
    void searchByWorkspaceIdShouldReturnAllPagesForBlankQuery() {
        when(workspaceRepository.findById(1L))
                .thenReturn(Optional.of(workspace));
        when(pageRepository.findByWorkspaceId(1L))
                .thenReturn(List.of(page));

        List<PageView> result = pageService.searchByWorkspaceId(1L, "  ");

        assertEquals(1, result.size());
        assertEquals("Introduction to Cybersecurity", result.get(0).title());

        verify(pageRepository).findByWorkspaceId(1L);
        verify(pageRepository, never())
                .searchByWorkspaceId(anyLong(), anyString());
    }

    @Test
    void searchByWorkspaceIdShouldThrowWhenWorkspaceDoesNotExist() {
        when(workspaceRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.searchByWorkspaceId(99L, "security")
        );

        verify(pageRepository, never())
                .searchByWorkspaceId(anyLong(), anyString());
    }

    @Test
    void findByIdShouldReturnPageView() {
        when(pageRepository.findById(10L))
                .thenReturn(Optional.of(page));

        PageView result = pageService.findById(1L, 10L);

        assertEquals(10L, result.id());
        assertEquals(1L, result.workspaceId());
        assertEquals("Introduction to Cybersecurity", result.title());
        assertEquals("Cybersecurity learning notes.", result.content());
    }

    @Test
    void findByIdShouldThrowWhenPageDoesNotExist() {
        when(pageRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.findById(1L, 99L)
        );
    }

    @Test
    void findByIdShouldRejectPageFromAnotherWorkspace() {
        when(pageRepository.findById(10L))
                .thenReturn(Optional.of(page));

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.findById(2L, 10L)
        );
    }

    @Test
    void createShouldSavePageWithTrimmedTitle() {
        when(workspaceRepository.findById(1L))
                .thenReturn(Optional.of(workspace));
        when(pageRepository.save(any(Page.class)))
                .thenAnswer(invocation -> {
                    Page saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 11L);
                    return saved;
                });

        PageView result = pageService.create(
                1L,
                "  SOC Analyst Roadmap  ",
                "Learning SIEM and incident response."
        );

        assertEquals(11L, result.id());
        assertEquals(1L, result.workspaceId());
        assertEquals("SOC Analyst Roadmap", result.title());
        assertEquals(
                "Learning SIEM and incident response.",
                result.content()
        );

        verify(pageRepository).save(any(Page.class));
    }

    @Test
    void createShouldSanitizeRichTextContent() {
        when(workspaceRepository.findById(1L))
                .thenReturn(Optional.of(workspace));
        when(pageRepository.save(any(Page.class)))
                .thenAnswer(invocation -> {
                    Page saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 11L);
                    return saved;
                });

        PageView result = pageService.create(
                1L,
                "Security Notes",
                "<p>Safe</p><script>alert('xss')</script>"
        );

        assertTrue(result.content().contains("<p>Safe</p>"));
        assertFalse(result.content().contains("<script"));
        assertFalse(result.content().contains("alert"));
    }

    @Test
    void createShouldDefaultNullContentToEmptyString() {
        when(workspaceRepository.findById(1L))
                .thenReturn(Optional.of(workspace));
        when(pageRepository.save(any(Page.class)))
                .thenAnswer(invocation -> {
                    Page saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 11L);
                    return saved;
                });

        PageView result = pageService.create(1L, "New Page", null);

        assertEquals("", result.content());
    }

    @Test
    void createShouldRejectBlankTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> pageService.create(1L, "   ", "Content")
        );

        verify(workspaceRepository, never()).findById(anyLong());
        verify(pageRepository, never()).save(any());
    }

    @Test
    void createShouldThrowWhenWorkspaceDoesNotExist() {
        when(workspaceRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.create(99L, "New Page", "Content")
        );

        verify(pageRepository, never()).save(any());
    }

    @Test
    void updateShouldModifyExistingPage() {
        when(pageRepository.findById(10L))
                .thenReturn(Optional.of(page));
        when(pageRepository.save(page)).thenReturn(page);

        PageView result = pageService.update(
                1L,
                10L,
                "  Updated Page  ",
                "Updated content."
        );

        assertEquals("Updated Page", result.title());
        assertEquals("Updated content.", result.content());

        verify(pageRepository).save(page);
    }

    @Test
    void updateShouldSanitizeRichTextContent() {
        when(pageRepository.findById(10L))
                .thenReturn(Optional.of(page));
        when(pageRepository.save(page)).thenReturn(page);

        PageView result = pageService.update(
                1L,
                10L,
                "Security Notes",
                "<h2>Safe heading</h2><script>alert('xss')</script>"
        );

        assertTrue(result.content().contains("<h2>Safe heading</h2>"));
        assertFalse(result.content().contains("<script"));
        assertFalse(result.content().contains("alert"));
    }

    @Test
    void updateShouldDefaultNullContentToEmptyString() {
        when(pageRepository.findById(10L))
                .thenReturn(Optional.of(page));
        when(pageRepository.save(page)).thenReturn(page);

        PageView result = pageService.update(1L, 10L, "Updated Page", null);

        assertEquals("", result.content());
    }

    @Test
    void updateShouldRejectBlankTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> pageService.update(1L, 10L, " ", "Content")
        );

        verify(pageRepository, never()).save(any());
    }

    @Test
    void updateShouldRejectPageFromAnotherWorkspace() {
        when(pageRepository.findById(10L))
                .thenReturn(Optional.of(page));

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.update(2L, 10L, "Updated", "Content")
        );

        verify(pageRepository, never()).save(any());
    }

    @Test
    void deleteShouldRemovePageFromCorrectWorkspace() {
        when(pageRepository.findById(10L))
                .thenReturn(Optional.of(page));

        pageService.delete(1L, 10L);

        verify(pageRepository).delete(page);
    }

    @Test
    void deleteShouldRejectPageFromAnotherWorkspace() {
        when(pageRepository.findById(10L))
                .thenReturn(Optional.of(page));

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.delete(2L, 10L)
        );

        verify(pageRepository, never()).delete(any());
    }

    @Test
    void deleteShouldThrowWhenPageDoesNotExist() {
        when(pageRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> pageService.delete(1L, 99L)
        );

        verify(pageRepository, never()).delete(any());
    }
}
