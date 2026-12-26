package com.pagecraft.controller;

import jakarta.persistence.EntityNotFoundException;

import com.pagecraft.security.SecurityConfig;
import com.pagecraft.dto.PageView;
import com.pagecraft.dto.WorkspaceView;
import com.pagecraft.dto.form.PageForm;
import com.pagecraft.service.PageService;
import com.pagecraft.service.UserService;
import com.pagecraft.service.WorkspaceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithAnonymousUser;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PageController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "owner@example.com")
class PageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PageService pageService;

    @MockitoBean
    private WorkspaceService workspaceService;

    @MockitoBean
    private UserService userService;

    private static final Long OWNER_ID = 1L;

    @BeforeEach
    void setUp() {
        when(userService.getRequiredUserIdByEmail("owner@example.com"))
                .thenReturn(OWNER_ID);
    }

    private WorkspaceView workspace() {
        return new WorkspaceView(
                1L,
                "Cybersecurity",
                "Security learning notes",
                OWNER_ID,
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
        when(workspaceService.findById(1L, OWNER_ID))
                .thenReturn(workspace());

        mockMvc.perform(get("/workspaces/1/pages/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("page-form"))
                .andExpect(model().attributeExists("workspace"))
                .andExpect(model().attributeExists("pageForm"))
                .andExpect(model().attribute(
                        "formAction", "/workspaces/1/pages"
                ));

        verify(workspaceService).findById(1L, OWNER_ID);
    }

    @Test
    void createPageShouldRedirectAfterSuccessfulCreation()
            throws Exception {
        when(pageService.create(
                1L, OWNER_ID,
                "Introduction to Cybersecurity", "Learning notes"
        )).thenReturn(page());

        mockMvc.perform(post("/workspaces/1/pages")
                        .with(csrf())
                        .param("title", "Introduction to Cybersecurity")
                        .param("content", "Learning notes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workspaces/1/pages/10"))
                .andExpect(flash().attribute(
                        "successMessage",
                        "Page created successfully."
                ));

        verify(pageService).create(
                1L, OWNER_ID,
                "Introduction to Cybersecurity", "Learning notes"
        );
    }

    @Test
    void createPageShouldReturnFormWhenTitleIsBlank()
            throws Exception {
        when(workspaceService.findById(1L, OWNER_ID))
                .thenReturn(workspace());

        mockMvc.perform(post("/workspaces/1/pages")
                        .with(csrf())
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
                anyLong(), anyLong(), anyString(), anyString()
        );
    }

    @Test
    void showPageShouldDisplayWorkspaceAndPage() throws Exception {
        when(workspaceService.findById(1L, OWNER_ID))
                .thenReturn(workspace());
        when(pageService.findById(1L, 10L, OWNER_ID))
                .thenReturn(page());

        mockMvc.perform(get("/workspaces/1/pages/10"))
                .andExpect(status().isOk())
                .andExpect(view().name("page-view"))
                .andExpect(model().attributeExists("workspace"))
                .andExpect(model().attributeExists("page"));

        verify(workspaceService).findById(1L, OWNER_ID);
        verify(pageService).findById(1L, 10L, OWNER_ID);
    }

    @Test
    void editPageShouldPopulateFormWithExistingPageData()
            throws Exception {
        when(pageService.findById(1L, 10L, OWNER_ID))
                .thenReturn(page());
        when(workspaceService.findById(1L, OWNER_ID))
                .thenReturn(workspace());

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

        verify(pageService).findById(1L, 10L, OWNER_ID);
    }

    @Test
    void updatePageShouldRedirectAfterSuccessfulUpdate()
            throws Exception {
        mockMvc.perform(post("/workspaces/1/pages/10")
                        .with(csrf())
                        .param("title", "Updated title")
                        .param("content", "Updated content"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workspaces/1/pages/10"))
                .andExpect(flash().attribute(
                        "successMessage",
                        "Page updated successfully."
                ));

        verify(pageService).update(
                1L, 10L, OWNER_ID, "Updated title", "Updated content"
        );
    }

    @Test
    void updatePageShouldReturnFormWhenTitleIsBlank()
            throws Exception {
        when(workspaceService.findById(1L, OWNER_ID))
                .thenReturn(workspace());
        when(pageService.findById(1L, 10L, OWNER_ID))
                .thenReturn(page());

        mockMvc.perform(post("/workspaces/1/pages/10")
                        .with(csrf())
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
                anyLong(), anyLong(), anyLong(), anyString(), anyString()
        );
    }

    @Test
    void deletePageShouldRedirectToWorkspace() throws Exception {
        mockMvc.perform(post("/workspaces/1/pages/10/delete")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workspaces/1"))
                .andExpect(flash().attribute(
                        "successMessage",
                        "Page deleted successfully."
                ));

        verify(pageService).delete(1L, 10L, OWNER_ID);
    }

    @Test
    void autosaveNewPageShouldCreatePageAndReturnPageId()
            throws Exception {
        when(pageService.create(
                1L, OWNER_ID, "Autosaved page", "<p>My notes</p>"
        )).thenReturn(page());

        mockMvc.perform(post("/workspaces/1/pages/autosave")
                        .with(csrf())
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
                1L, OWNER_ID, "Autosaved page", "<p>My notes</p>"
        );
    }

    @Test
    void autosaveExistingPageShouldUpdatePageAndReturnPageId()
            throws Exception {
        when(pageService.update(
                1L, 10L, OWNER_ID,
                "Updated notes", "<p>Latest content</p>"
        )).thenReturn(page());

        mockMvc.perform(post("/workspaces/1/pages/10/autosave")
                        .with(csrf())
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
                1L, 10L, OWNER_ID,
                "Updated notes", "<p>Latest content</p>"
        );
    }

    @Test
    void autosaveNewPageShouldRejectBlankTitle()
            throws Exception {
        mockMvc.perform(post("/workspaces/1/pages/autosave")
                        .with(csrf())
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": " ",
                                    "content": "<p>My notes</p>"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(pageService, never()).create(
                anyLong(), anyLong(), anyString(), anyString()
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
                        .with(csrf())
                        .contentType("application/json")
                        .content(request))
                .andExpect(status().isBadRequest());

        verify(pageService, never()).create(
                anyLong(), anyLong(), anyString(), anyString()
        );
    }

    @Test
    void missingPageShouldReturnNotFoundHtmlPage() throws Exception {
        when(workspaceService.findById(1L, OWNER_ID))
                .thenReturn(workspace());

        when(pageService.findById(1L, 999L, OWNER_ID))
                .thenThrow(new EntityNotFoundException());

        mockMvc.perform(get("/workspaces/1/pages/999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Test
    void missingAutosavePageShouldReturnNotFoundJson()
            throws Exception {
        when(pageService.update(
                eq(1L), eq(999L), eq(OWNER_ID),
                anyString(), anyString()
        )).thenThrow(new EntityNotFoundException());

        mockMvc.perform(post("/workspaces/1/pages/999/autosave")
                        .with(csrf())
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": "Updated page",
                                    "content": "<p>My notes</p>"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        "application/json"
                ))
                .andExpect(jsonPath("$.message").value(
                        "The page or workspace could not be found."
                ));
    }

    @Test
    void unexpectedPageErrorShouldReturnInternalServerErrorHtml()
            throws Exception {
        when(workspaceService.findById(1L, OWNER_ID))
                .thenThrow(new IllegalStateException("Unexpected failure"));

        mockMvc.perform(get("/workspaces/1/pages/new"))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error/500"));
    }

    @Test
    void unexpectedAutosaveErrorShouldReturnInternalServerErrorJson()
            throws Exception {
        when(pageService.create(
                eq(1L), eq(OWNER_ID),
                anyString(), anyString()
        )).thenThrow(new IllegalStateException("Unexpected failure"));

        mockMvc.perform(post("/workspaces/1/pages/autosave")
                        .with(csrf())
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": "Autosaved page",
                                    "content": "<p>My notes</p>"
                                }
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(
                        "application/json"
                ))
                .andExpect(jsonPath("$.message").value(
                        "Pagecraft couldn't save your changes. Please try again."
                ));
    }



    @Test
    @WithAnonymousUser
    void anonymousUserShouldNotAccessPage() throws Exception {
        mockMvc.perform(get("/workspaces/1/pages/10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));

        verifyNoInteractions(pageService, workspaceService, userService);
    }

    @Test
    void autosaveWithoutCsrfShouldBeForbidden() throws Exception {
        mockMvc.perform(post("/workspaces/1/pages/autosave")
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": "Unauthorized page",
                                    "content": "<p>Must not be saved</p>"
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(pageService, never()).create(
                anyLong(), anyLong(), anyString(), anyString()
        );
    }

}
