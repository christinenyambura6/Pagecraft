package com.pagecraft.controller;

import com.pagecraft.security.SecurityConfig;
import com.pagecraft.dto.WorkspaceView;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WorkspaceController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "owner@example.com")
class WorkspaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkspaceService workspaceService;

    @MockitoBean
    private PageService pageService;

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

    @Test
    void homeShouldDisplayOnlyCurrentUsersWorkspaces() throws Exception {
        when(workspaceService.findAll(OWNER_ID))
                .thenReturn(List.of(workspace()));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("workspaces"))
                .andExpect(model().attributeExists("workspaceForm"));

        verify(workspaceService).findAll(OWNER_ID);
        verify(userService).getRequiredUserIdByEmail("owner@example.com");
    }

    @Test
    void createWorkspaceShouldAssignCurrentUserAndRedirect()
            throws Exception {
        when(workspaceService.create(
                OWNER_ID, "Cybersecurity", "Security learning notes"
        )).thenReturn(workspace());

        mockMvc.perform(post("/workspaces")
                        .with(csrf())
                        .param("name", "Cybersecurity")
                        .param("description", "Security learning notes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workspaces/1"))
                .andExpect(flash().attribute(
                        "successMessage",
                        "Workspace created successfully."
                ));

        verify(workspaceService).create(
                OWNER_ID, "Cybersecurity", "Security learning notes"
        );
    }

    @Test
    void createWorkspaceShouldReturnIndexWhenNameIsBlank()
            throws Exception {
        when(workspaceService.findAll(OWNER_ID))
                .thenReturn(List.of(workspace()));

        mockMvc.perform(post("/workspaces")
                        .with(csrf())
                        .param("name", " ")
                        .param("description", "Some description"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("workspaces"))
                .andExpect(model().attributeHasFieldErrors(
                        "workspaceForm", "name"
                ));

        verify(workspaceService, never()).create(
                anyLong(), anyString(), anyString()
        );
    }

    @Test
    void showWorkspaceShouldDisplayWorkspaceAndPages() throws Exception {
        when(workspaceService.findById(1L, OWNER_ID))
                .thenReturn(workspace());
        when(pageService.searchByWorkspaceId(1L, OWNER_ID, ""))
                .thenReturn(List.of());

        mockMvc.perform(get("/workspaces/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("workspace"))
                .andExpect(model().attributeExists("workspace"))
                .andExpect(model().attributeExists("pages"))
                .andExpect(model().attribute("query", ""));

        verify(workspaceService).findById(1L, OWNER_ID);
        verify(pageService).searchByWorkspaceId(1L, OWNER_ID, "");
    }

    @Test
    void showWorkspaceShouldPassSearchQueryToPageService()
            throws Exception {
        when(workspaceService.findById(1L, OWNER_ID))
                .thenReturn(workspace());
        when(pageService.searchByWorkspaceId(1L, OWNER_ID, "security"))
                .thenReturn(List.of());

        mockMvc.perform(get("/workspaces/1").param("q", "security"))
                .andExpect(status().isOk())
                .andExpect(view().name("workspace"))
                .andExpect(model().attribute("query", "security"));

        verify(pageService).searchByWorkspaceId(
                1L, OWNER_ID, "security"
        );
    }

    @Test
    void deleteWorkspaceShouldDeleteOnlyForCurrentUser()
            throws Exception {
        mockMvc.perform(post("/workspaces/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute(
                        "successMessage",
                        "Workspace deleted successfully."
                ));

        verify(workspaceService).delete(1L, OWNER_ID);
    }

    @Test
    void homeShouldPreserveExistingWorkspaceForm() throws Exception {
        when(workspaceService.findAll(OWNER_ID))
                .thenReturn(List.of(workspace()));

        mockMvc.perform(get("/")
                        .flashAttr("workspaceForm",
                                new com.pagecraft.dto.form.WorkspaceForm()))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("workspaceForm"));

        verify(workspaceService).findAll(OWNER_ID);
    }


    @Test
    @WithAnonymousUser
    void anonymousUserShouldBeRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/workspaces/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));

        verifyNoInteractions(workspaceService, pageService, userService);
    }

    @Test
    void createWorkspaceWithoutCsrfShouldBeForbidden() throws Exception {
        mockMvc.perform(post("/workspaces")
                        .param("name", "Unauthorized Workspace")
                        .param("description", "Must not be created"))
                .andExpect(status().isForbidden());

        verify(workspaceService, never()).create(
                anyLong(), anyString(), anyString()
        );
    }

}
