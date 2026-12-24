package com.pagecraft.entity;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EntityLifecycleTest {

    @Test
    void appUserShouldStoreAndReturnItsProperties() {
        AppUser user = new AppUser();

        user.setDisplayName("Christine");
        user.setEmail("christine@example.com");
        user.setPasswordHash("encoded-password");

        assertNull(user.getId());
        assertEquals("Christine", user.getDisplayName());
        assertEquals("christine@example.com", user.getEmail());
        assertEquals("encoded-password", user.getPasswordHash());
        assertNull(user.getCreatedAt());
        assertNull(user.getUpdatedAt());
    }

    @Test
    void appUserShouldInitializeAndUpdateTimestamps()
            throws InterruptedException {
        AppUser user = new AppUser();

        user.onCreate();

        Instant createdAt = user.getCreatedAt();
        Instant initialUpdatedAt = user.getUpdatedAt();

        assertNotNull(createdAt);
        assertEquals(createdAt, initialUpdatedAt);

        Thread.sleep(2);
        user.onUpdate();

        assertEquals(createdAt, user.getCreatedAt());
        assertTrue(user.getUpdatedAt().isAfter(initialUpdatedAt));
    }

    @Test
    void workspaceShouldStoreAndReturnItsProperties() {
        Workspace workspace = new Workspace();
        AppUser owner = new AppUser();

        workspace.setName("Cybersecurity");
        workspace.setDescription("Security learning notes");
        workspace.setOwner(owner);

        assertNull(workspace.getId());
        assertEquals("Cybersecurity", workspace.getName());
        assertEquals("Security learning notes",
                workspace.getDescription());
        assertSame(owner, workspace.getOwner());
        assertNotNull(workspace.getPages());
        assertTrue(workspace.getPages().isEmpty());
        assertNull(workspace.getCreatedAt());
        assertNull(workspace.getUpdatedAt());
    }

    @Test
    void workspaceShouldManageItsPagesCollection() {
        Workspace workspace = new Workspace();
        Page page = new Page();

        workspace.getPages().add(page);

        assertEquals(List.of(page), workspace.getPages());
    }

    @Test
    void workspaceShouldInitializeAndUpdateTimestamps()
            throws InterruptedException {
        Workspace workspace = new Workspace();

        workspace.onCreate();

        Instant createdAt = workspace.getCreatedAt();
        Instant initialUpdatedAt = workspace.getUpdatedAt();

        assertNotNull(createdAt);
        assertEquals(createdAt, initialUpdatedAt);

        Thread.sleep(2);
        workspace.onUpdate();

        assertEquals(createdAt, workspace.getCreatedAt());
        assertTrue(workspace.getUpdatedAt().isAfter(initialUpdatedAt));
    }
}
