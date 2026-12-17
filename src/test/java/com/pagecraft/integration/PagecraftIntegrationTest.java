package com.pagecraft.integration;

import com.pagecraft.dto.PageView;
import com.pagecraft.dto.WorkspaceView;
import com.pagecraft.service.PageService;
import com.pagecraft.service.WorkspaceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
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
    private WorkspaceService workspaceService;

    @Autowired
    private PageService pageService;

    @BeforeEach
    void cleanDatabase() {
        workspaceService.findAll().forEach(
                workspace -> workspaceService.delete(workspace.id())
        );
    }

    @Test
    void shouldCreateAndRetrieveWorkspace() {
        WorkspaceView created = workspaceService.create(
                "Integration Testing",
                "Testing with real PostgreSQL"
        );

        WorkspaceView retrieved = workspaceService.findById(created.id());

        assertThat(retrieved.name()).isEqualTo("Integration Testing");
        assertThat(retrieved.description())
                .isEqualTo("Testing with real PostgreSQL");
        assertThat(retrieved.pageCount()).isZero();
    }

    @Test
    void shouldCreateAndRetrievePageWithinWorkspace() {
        WorkspaceView workspace = workspaceService.create(
                "Cybersecurity",
                "Security learning workspace"
        );

        PageView created = pageService.create(
                workspace.id(),
                "Introduction to SOC",
                "A Security Operations Center monitors and responds to threats."
        );

        PageView retrieved = pageService.findById(
                workspace.id(),
                created.id()
        );

        assertThat(retrieved.title()).isEqualTo("Introduction to SOC");
        assertThat(retrieved.workspaceId()).isEqualTo(workspace.id());
        assertThat(retrieved.content())
                .contains("monitors and responds to threats");

        assertThat(workspaceService.findById(workspace.id()).pageCount())
                .isEqualTo(1);
    }

    @Test
    void shouldUpdatePageAndPersistChanges() {
        WorkspaceView workspace = workspaceService.create(
                "SOC Learning",
                "Integration test workspace"
        );

        PageView page = pageService.create(
                workspace.id(),
                "Original Title",
                "Original content"
        );

        pageService.update(
                workspace.id(),
                page.id(),
                "Updated Title",
                "Updated content"
        );

        PageView retrieved = pageService.findById(
                workspace.id(),
                page.id()
        );

        assertThat(retrieved.title()).isEqualTo("Updated Title");
        assertThat(retrieved.content()).isEqualTo("Updated content");
    }

    @Test
    void shouldDeletePageWithoutDeletingWorkspace() {
        WorkspaceView workspace = workspaceService.create(
                "Deletion Test",
                "Testing page deletion"
        );

        PageView page = pageService.create(
                workspace.id(),
                "Temporary Page",
                "This page will be deleted"
        );

        pageService.delete(workspace.id(), page.id());

        assertThat(pageService.findByWorkspaceId(workspace.id()))
                .isEmpty();
        assertThat(workspaceService.findById(workspace.id()).name())
                .isEqualTo("Deletion Test");
    }

    @Test
    void shouldCascadeDeletePagesWhenWorkspaceIsDeleted() {
        WorkspaceView workspace = workspaceService.create(
                "Cascade Test",
                "Testing cascade deletion"
        );

        pageService.create(workspace.id(), "Page One", "Content one");
        pageService.create(workspace.id(), "Page Two", "Content two");

        assertThat(workspaceService.findById(workspace.id()).pageCount())
                .isEqualTo(2);

        workspaceService.delete(workspace.id());

        assertThat(workspaceService.findAll()).isEmpty();
    }
}
