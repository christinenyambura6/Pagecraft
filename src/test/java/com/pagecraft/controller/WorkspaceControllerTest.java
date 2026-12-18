package com.pagecraft.controller;

import com.pagecraft.dto.WorkspaceView;
import com.pagecraft.service.PageService;
import com.pagecraft.service.WorkspaceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WorkspaceController.class)
class WorkspaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WorkspaceService workspaceService;

    @MockBean
    private PageService pageService;

    private WorkspaceView workspace() {
        return new WorkspaceView(
                1L,
                "Cybersecurity",
                "Security learning notes",
                2L,
                Instant.EPOCH,
                Instant.EPOCH
        );
    }

    @Test
    void homeShouldDisplayWorkspacesAndWorkspaceForm() throws Exception {
        when(workspaceService.findAll()).thenReturn(List.of(workspace()));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("workspaces"))
                .andExpect(model().attributeExists("workspaceForm"));

        verify(workspaceService).findAll();
    }

    @Test
    void createWorkspaceShouldRedirectAfterSuccessfulCreation()
            throws Exception {
        when(workspaceService.create(
                "Cybersecurity",
                "Security learning notes"
        )).thenReturn(workspace());

        mockMvc.perform(post("/workspaces")
                        .param("name", "Cybersecurity")
                        .param("description", "Security learning notes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workspaces/1"))
                .andExpect(flash().attribute(
                        "successMessage",
                        "Workspace created successfully."
                ));

        verify(workspaceService).create(
                "Cybersecurity",
                "Security learning notes"
        );
    }

    @Test
    void createWorkspaceShouldReturnIndexWhenNameIsBlank()
            throws Exception {
        when(workspaceService.findAll()).thenReturn(List.of(workspace()));

        mockMvc.perform(post("/workspaces")
                        .param("name", " ")
                        .param("description", "Some description"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("workspaces"))
                .andExpect(model().attributeHasFieldErrors(
                        "workspaceForm", "name"
                ));

        verify(workspaceService, never()).create(anyString(), anyString());
    }

    @Test
    void showWorkspaceShouldDisplayWorkspaceAndPages() throws Exception {
        when(workspaceService.findById(1L)).thenReturn(workspace());
        when(pageService.searchByWorkspaceId(1L, ""))
                .thenReturn(List.of());

        mockMvc.perform(get("/workspaces/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("workspace"))
                .andExpect(model().attributeExists("workspace"))
                .andExpect(model().attributeExists("pages"))
                .andExpect(model().attribute("query", ""));

        verify(workspaceService).findById(1L);
        verify(pageService).searchByWorkspaceId(1L, "");
    }

    @Test
    void showWorkspaceShouldPassSearchQueryToPageService() throws Exception {
        when(workspaceService.findById(1L)).thenReturn(workspace());
        when(pageService.searchByWorkspaceId(1L, "security"))
                .thenReturn(List.of());

        mockMvc.perform(get("/workspaces/1").param("q", "security"))
                .andExpect(status().isOk())
                .andExpect(view().name("workspace"))
                .andExpect(model().attribute("query", "security"));

        verify(pageService).searchByWorkspaceId(1L, "security");
    }

    @Test
    void deleteWorkspaceShouldRedirectHome() throws Exception {
        mockMvc.perform(post("/workspaces/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute(
                        "successMessage",
                        "Workspace deleted successfully."
                ));

        verify(workspaceService).delete(1L);
    }

    @Test
    void homeShouldPreserveExistingWorkspaceForm() throws Exception {
        when(workspaceService.findAll()).thenReturn(List.of(workspace()));

        mockMvc.perform(get("/")
                        .flashAttr("workspaceForm",
                                new com.pagecraft.dto.form.WorkspaceForm()))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("workspaceForm"));

        verify(workspaceService).findAll();
    }
}
