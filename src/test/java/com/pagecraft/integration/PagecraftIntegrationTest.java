package com.pagecraft.integration;

import com.pagecraft.dto.PageView;
import com.pagecraft.dto.WorkspaceView;
import com.pagecraft.entity.AppUser;
import com.pagecraft.service.PageService;
import com.pagecraft.service.UserService;
import com.pagecraft.service.WorkspaceService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PagecraftIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName("pagecraft_test")
                    .withUsername("test_user")
                    .withPassword("test_password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Environment environment;

    @Autowired
    private WorkspaceService workspaceService;

    @Autowired
    private PageService pageService;

    @Autowired
    private UserService userService;

    private Long ownerId;
    private String ownerEmail;

    @BeforeEach
    void createTestAccount() {
        ownerEmail = "integration-" + UUID.randomUUID()
                + "@example.test";
        AppUser user = userService.register(
                "Integration Tester",
                ownerEmail,
                "IntegrationPass123!"
        );
        ownerId = user.getId();
    }

    @Test
    void shouldConfigureThirtyMinuteSessionTimeout() {
        assertThat(environment.getProperty(
                "server.servlet.session.timeout"
        )).isEqualTo("30m");
    }

    @Test
    void shouldConfigureSecureSessionCookieDefaults() {
        assertThat(environment.getProperty(
                "server.servlet.session.cookie.http-only",
                Boolean.class
        )).isTrue();

        assertThat(environment.getProperty(
                "server.servlet.session.cookie.same-site"
        )).isEqualTo("lax");

        assertThat(environment.getProperty(
                "server.servlet.session.cookie.secure",
                Boolean.class
        )).isFalse();
    }

    @Test
    void shouldCreateAndRetrieveWorkspace() {
        WorkspaceView created = workspaceService.create(
                ownerId,
                "Integration Testing",
                "Testing with real PostgreSQL"
        );

        WorkspaceView retrieved =
                workspaceService.findById(created.id(), ownerId);

        assertThat(retrieved.name()).isEqualTo("Integration Testing");
        assertThat(retrieved.description())
                .isEqualTo("Testing with real PostgreSQL");
        assertThat(retrieved.pageCount()).isZero();
    }

    @Test
    void shouldCreateAndRetrievePageWithinWorkspace() {
        WorkspaceView workspace = workspaceService.create(
                ownerId,
                "Cybersecurity",
                "Security learning workspace"
        );

        PageView created = pageService.create(
                workspace.id(),
                ownerId,
                "Introduction to SOC",
                "A Security Operations Center monitors and responds to threats."
        );

        PageView retrieved = pageService.findById(
                workspace.id(),
                created.id(),
                ownerId
        );

        assertThat(retrieved.title()).isEqualTo("Introduction to SOC");
        assertThat(retrieved.workspaceId()).isEqualTo(workspace.id());
        assertThat(retrieved.content())
                .contains("monitors and responds to threats");

        assertThat(workspaceService.findById(
                workspace.id(), ownerId
        ).pageCount()).isEqualTo(1);
    }

    @Test
    void shouldSearchPagesWithoutCrossingWorkspaces() {
        WorkspaceView firstWorkspace = workspaceService.create(
                ownerId, "Primary Workspace", "Search test workspace"
        );
        WorkspaceView secondWorkspace = workspaceService.create(
                ownerId, "Secondary Workspace", "Another search workspace"
        );

        PageView titleMatch = pageService.create(
                firstWorkspace.id(), ownerId,
                "SOC Investigation Guide", "Incident response notes"
        );
        PageView contentMatch = pageService.create(
                firstWorkspace.id(), ownerId,
                "Threat Monitoring",
                "Notes about suspicious authentication activity"
        );
        pageService.create(
                secondWorkspace.id(), ownerId,
                "SOC Reference", "This belongs to another workspace"
        );

        List<PageView> titleResults = pageService.searchByWorkspaceId(
                firstWorkspace.id(), ownerId, "sOc"
        );
        List<PageView> contentResults = pageService.searchByWorkspaceId(
                firstWorkspace.id(), ownerId, "AUTHENTICATION"
        );

        assertThat(titleResults)
                .extracting(PageView::id)
                .containsExactly(titleMatch.id());
        assertThat(contentResults)
                .extracting(PageView::id)
                .containsExactly(contentMatch.id());
    }

    @Test
    void shouldReturnAllPagesForBlankSearch() {
        WorkspaceView workspace = workspaceService.create(
                ownerId, "Blank Search Workspace", "Testing blank queries"
        );
        pageService.create(
                workspace.id(), ownerId, "First Page", "First content"
        );
        pageService.create(
                workspace.id(), ownerId, "Second Page", "Second content"
        );

        List<PageView> results = pageService.searchByWorkspaceId(
                workspace.id(), ownerId, "   "
        );

        assertThat(results).hasSize(2);
    }

    @Test
    void shouldUpdatePageAndPersistChanges() {
        WorkspaceView workspace = workspaceService.create(
                ownerId, "SOC Learning", "Integration test workspace"
        );
        PageView page = pageService.create(
                workspace.id(), ownerId, "Original Title", "Original content"
        );

        pageService.update(
                workspace.id(), page.id(), ownerId,
                "Updated Title", "Updated content"
        );

        PageView retrieved = pageService.findById(
                workspace.id(), page.id(), ownerId
        );

        assertThat(retrieved.title()).isEqualTo("Updated Title");
        assertThat(retrieved.content()).isEqualTo("Updated content");
    }

    @Test
    void shouldDeletePageWithoutDeletingWorkspace() {
        WorkspaceView workspace = workspaceService.create(
                ownerId, "Deletion Test", "Testing page deletion"
        );
        PageView page = pageService.create(
                workspace.id(), ownerId,
                "Temporary Page", "This page will be deleted"
        );

        pageService.delete(workspace.id(), page.id(), ownerId);

        assertThat(pageService.findByWorkspaceId(
                workspace.id(), ownerId
        )).isEmpty();
        assertThat(workspaceService.findById(
                workspace.id(), ownerId
        ).name()).isEqualTo("Deletion Test");
    }

    @Test
    void shouldCascadeDeletePagesWhenOwnedWorkspaceIsDeleted() {
        WorkspaceView workspace = workspaceService.create(
                ownerId, "Cascade Test", "Testing cascade deletion"
        );

        pageService.create(
                workspace.id(), ownerId, "Page One", "Content one"
        );
        pageService.create(
                workspace.id(), ownerId, "Page Two", "Content two"
        );

        assertThat(workspaceService.findById(
                workspace.id(), ownerId
        ).pageCount()).isEqualTo(2);

        workspaceService.delete(workspace.id(), ownerId);

        assertThat(workspaceService.findAll(ownerId)).isEmpty();
    }

    @Test
    void shouldPreventOneUserAccessingAnotherUsersWorkspaceAndPages() {
        AppUser secondUser = userService.register(
                "Second Tester",
                "second-" + UUID.randomUUID() + "@example.test",
                "AnotherPass12345!"
        );

        WorkspaceView firstUsersWorkspace = workspaceService.create(
                ownerId, "Private Workspace", "Belongs to first user"
        );
        PageView firstUsersPage = pageService.create(
                firstUsersWorkspace.id(), ownerId,
                "Private Page", "Confidential content"
        );

        Long secondOwnerId = secondUser.getId();

        assertThat(workspaceService.findAll(secondOwnerId)).isEmpty();

        assertThatThrownBy(() ->
                workspaceService.findById(
                        firstUsersWorkspace.id(), secondOwnerId
                )
        ).isInstanceOf(EntityNotFoundException.class);

        assertThatThrownBy(() ->
                pageService.findById(
                        firstUsersWorkspace.id(),
                        firstUsersPage.id(),
                        secondOwnerId
                )
        ).isInstanceOf(EntityNotFoundException.class);

        assertThatThrownBy(() ->
                pageService.create(
                        firstUsersWorkspace.id(),
                        secondOwnerId,
                        "Unauthorized Page",
                        "Should not be saved"
                )
        ).isInstanceOf(EntityNotFoundException.class);

        assertThatThrownBy(() ->
                pageService.update(
                        firstUsersWorkspace.id(),
                        firstUsersPage.id(),
                        secondOwnerId,
                        "Hijacked Page",
                        "Should not be saved"
                )
        ).isInstanceOf(EntityNotFoundException.class);

        assertThatThrownBy(() ->
                pageService.delete(
                        firstUsersWorkspace.id(),
                        firstUsersPage.id(),
                        secondOwnerId
                )
        ).isInstanceOf(EntityNotFoundException.class);

        assertThatThrownBy(() ->
                workspaceService.delete(
                        firstUsersWorkspace.id(), secondOwnerId
                )
        ).isInstanceOf(EntityNotFoundException.class);

        assertThat(pageService.findById(
                firstUsersWorkspace.id(),
                firstUsersPage.id(),
                ownerId
        ).title()).isEqualTo("Private Page");
    }

    @Test
    void shouldPreventAuthenticatedUserAccessingAnotherUsersResources()
            throws Exception {
        AppUser secondUser = userService.register(
                "Second HTTP Tester",
                "second-http-" + UUID.randomUUID() + "@example.test",
                "AnotherPass12345!"
        );

        WorkspaceView privateWorkspace = workspaceService.create(
                ownerId, "HTTP Private Workspace", "Private to first user"
        );

        PageView privatePage = pageService.create(
                privateWorkspace.id(), ownerId,
                "HTTP Private Page", "Private content"
        );

        mockMvc.perform(get("/workspaces/" + privateWorkspace.id())
                        .with(user(secondUser.getEmail())))
                .andExpect(status().isNotFound());

        mockMvc.perform(get(
                        "/workspaces/" + privateWorkspace.id()
                                + "/pages/" + privatePage.id()
                ).with(user(secondUser.getEmail())))
                .andExpect(status().isNotFound());

        mockMvc.perform(get(
                        "/workspaces/" + privateWorkspace.id()
                                + "/pages/" + privatePage.id() + "/edit"
                ).with(user(secondUser.getEmail())))
                .andExpect(status().isNotFound());

        assertThat(pageService.findById(
                privateWorkspace.id(), privatePage.id(), ownerId
        ).title()).isEqualTo("HTTP Private Page");
    }

    @Test
    void shouldAllowPublicAccessToLoginAndRegistrationPages()
            throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRedirectUnauthenticatedUsersToLogin()
            throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void shouldAllowAuthenticatedUserToAccessDashboard()
            throws Exception {
        mockMvc.perform(get("/").with(user(ownerEmail)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldAuthenticateUserWithValidCredentials()
            throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", ownerEmail)
                        .param("password", "IntegrationPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void shouldRejectInvalidLoginCredentials()
            throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", ownerEmail)
                        .param("password", "WrongPassword123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void shouldChangeSessionIdAfterSuccessfulLogin()
            throws Exception {
        MockHttpSession preAuthenticationSession = new MockHttpSession();
        String originalSessionId = preAuthenticationSession.getId();

        var loginResult = mockMvc.perform(post("/login")
                        .session(preAuthenticationSession)
                        .with(csrf())
                        .param("username", ownerEmail)
                        .param("password", "IntegrationPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        MockHttpSession authenticatedSession = (MockHttpSession)
                loginResult.getRequest().getSession(false);

        assertThat(authenticatedSession).isNotNull();
        assertThat(authenticatedSession.getId())
                .isNotEqualTo(originalSessionId);
    }

    @Test
    void shouldLogoutAuthenticatedUser()
            throws Exception {
        mockMvc.perform(post("/logout")
                        .with(user(ownerEmail))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }


    @Test
    void shouldInvalidateRealLoginSessionAfterLogout()
            throws Exception {
        var loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", ownerEmail)
                        .param("password", "IntegrationPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        MockHttpSession session = (MockHttpSession)
                loginResult.getRequest().getSession(false);

        assertThat(session).isNotNull();

        mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk());

        mockMvc.perform(post("/logout")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        assertThat(session.isInvalid()).isTrue();

        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

}
