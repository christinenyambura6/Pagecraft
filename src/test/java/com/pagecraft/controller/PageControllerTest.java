package com.pagecraft.controller;

import com.pagecraft.dto.PageView;
import com.pagecraft.dto.WorkspaceView;
import com.pagecraft.dto.form.PageForm;
import com.pagecraft.service.PageService;
import com.pagecraft.service.WorkspaceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PageController.class)
class PageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PageService pageService;

    @MockBean
    private WorkspaceService workspaceService;

    private WorkspaceView workspace() {
        return new WorkspaceView(
                1L,
                "Cybersecurity",
                "Security learning notes",
                1L,
                Instant.EPOCH,
                Instant.EPOCH
        );
    }

    private PageView page() {
        return new PageView(
                10L,
                1L,
                "Introduction to Cybersecurity",
                "Learning notes",
                Instant.EPOCH,
                Instant.EPOCH
        );
    }

    @Test
    void newPageShouldDisplayPageForm() throws Exception {
        when(workspaceService.findById(1L)).thenReturn(workspace());

        mockMvc.perform(get("/workspaces/1/pages/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("page-form"))
                .andExpect(model().attributeExists("workspace"))
                .andExpect(model().attributeExists("pageForm"))
                .andExpect(model().attribute(
                        "formAction", "/workspaces/1/pages"
                ));

        verify(workspaceService).findById(1L);
    }

    @Test
    void createPageShouldRedirectAfterSuccessfulCreation()
            throws Exception {
        when(pageService.create(
                1L,
                "Introduction to Cybersecurity",
                "Learning notes"
        )).thenReturn(page());

        mockMvc.perform(post("/workspaces/1/pages")
                        .param("title", "Introduction to Cybersecurity")
                        .param("content", "Learning notes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workspaces/1/pages/10"))
                .andExpect(flash().attribute(
                        "successMessage",
                        "Page created successfully."
                ));

        verify(pageService).create(
                1L,
                "Introduction to Cybersecurity",
                "Learning notes"
        );
    }

    @Test
    void createPageShouldReturnFormWhenTitleIsBlank()
            throws Exception {
        when(workspaceService.findById(1L)).thenReturn(workspace());

        mockMvc.perform(post("/workspaces/1/pages")
                        .param("title", " ")
                        .param("content", "Learning notes"))
                .andExpect(status().isOk())
                .andExpect(view().name("page-form"))
                .andExpect(model().attributeExists("workspace"))
                .andExpect(model().attributeExists("pageForm"))
                .andExpect(model().attributeHasFieldErrors(
                        "pageForm", "title"
                ));

        verify(pageService, never()).create(
                anyLong(), anyString(), anyString()
        );
    }

    @Test
    void showPageShouldDisplayWorkspaceAndPage() throws Exception {
        when(workspaceService.findById(1L)).thenReturn(workspace());
        when(pageService.findById(1L, 10L)).thenReturn(page());

        mockMvc.perform(get("/workspaces/1/pages/10"))
                .andExpect(status().isOk())
                .andExpect(view().name("page-view"))
                .andExpect(model().attributeExists("workspace"))
                .andExpect(model().attributeExists("page"));

        verify(workspaceService).findById(1L);
        verify(pageService).findById(1L, 10L);
    }

    @Test
    void editPageShouldPopulateFormWithExistingPageData()
            throws Exception {
        when(pageService.findById(1L, 10L)).thenReturn(page());
        when(workspaceService.findById(1L)).thenReturn(workspace());

        mockMvc.perform(get("/workspaces/1/pages/10/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("page-form"))
                .andExpect(model().attributeExists("workspace"))
                .andExpect(model().attributeExists("page"))
                .andExpect(model().attributeExists("pageForm"))
                .andExpect(model().attribute(
                        "formAction", "/workspaces/1/pages/10"
                ))
                .andExpect(result -> {
                    PageForm form = (PageForm) result.getModelAndView()
                            .getModel().get("pageForm");

                    assertEquals(
                            "Introduction to Cybersecurity",
                            form.getTitle()
                    );
                    assertEquals("Learning notes", form.getContent());
                });

        verify(pageService).findById(1L, 10L);
    }

    @Test
    void updatePageShouldRedirectAfterSuccessfulUpdate()
            throws Exception {
        mockMvc.perform(post("/workspaces/1/pages/10")
                        .param("title", "Updated title")
                        .param("content", "Updated content"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workspaces/1/pages/10"))
                .andExpect(flash().attribute(
                        "successMessage",
                        "Page updated successfully."
                ));

        verify(pageService).update(
                1L, 10L, "Updated title", "Updated content"
        );
    }

    @Test
    void updatePageShouldReturnFormWhenTitleIsBlank()
            throws Exception {
        when(workspaceService.findById(1L)).thenReturn(workspace());
        when(pageService.findById(1L, 10L)).thenReturn(page());

        mockMvc.perform(post("/workspaces/1/pages/10")
                        .param("title", " ")
                        .param("content", "Updated content"))
                .andExpect(status().isOk())
                .andExpect(view().name("page-form"))
                .andExpect(model().attributeExists("workspace"))
                .andExpect(model().attributeExists("page"))
                .andExpect(model().attributeExists("pageForm"))
                .andExpect(model().attributeHasFieldErrors(
                        "pageForm", "title"
                ));

        verify(pageService, never()).update(
                anyLong(), anyLong(), anyString(), anyString()
        );
    }

    @Test
    void deletePageShouldRedirectToWorkspace() throws Exception {
        mockMvc.perform(post("/workspaces/1/pages/10/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workspaces/1"))
                .andExpect(flash().attribute(
                        "successMessage",
                        "Page deleted successfully."
                ));

        verify(pageService).delete(1L, 10L);
    }

    @Test
    void autosaveNewPageShouldCreatePageAndReturnPageId()
            throws Exception {
        when(pageService.create(
                1L,
                "Autosaved page",
                "<p>My notes</p>"
        )).thenReturn(page());

        mockMvc.perform(post("/workspaces/1/pages/autosave")
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": "Autosaved page",
                                    "content": "<p>My notes</p>"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        "application/json"
                ))
                .andExpect(jsonPath("$.pageId").value(10));

        verify(pageService).create(
                1L, "Autosaved page", "<p>My notes</p>"
        );
    }

    @Test
    void autosaveExistingPageShouldUpdatePageAndReturnPageId()
            throws Exception {
        when(pageService.update(
                1L,
                10L,
                "Updated notes",
                "<p>Latest content</p>"
        )).thenReturn(page());

        mockMvc.perform(post("/workspaces/1/pages/10/autosave")
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": "Updated notes",
                                    "content": "<p>Latest content</p>"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageId").value(10));

        verify(pageService).update(
                1L, 10L, "Updated notes", "<p>Latest content</p>"
        );
    }

    @Test
    void autosaveNewPageShouldRejectBlankTitle()
            throws Exception {
        mockMvc.perform(post("/workspaces/1/pages/autosave")
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": " ",
                                    "content": "<p>My notes</p>"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(pageService, never()).create(
                anyLong(), anyString(), anyString()
        );
    }

    @Test
    void autosaveNewPageShouldRejectTitleLongerThan200Characters()
            throws Exception {
        String longTitle = "a".repeat(201);
        String request = """
                {
                    "title": "%s",
                    "content": "<p>My notes</p>"
                }
                """.formatted(longTitle);

        mockMvc.perform(post("/workspaces/1/pages/autosave")
                        .contentType("application/json")
                        .content(request))
                .andExpect(status().isBadRequest());

        verify(pageService, never()).create(
                anyLong(), anyString(), anyString()
        );
    }

}
