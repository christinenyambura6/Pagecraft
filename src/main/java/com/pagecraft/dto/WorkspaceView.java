package com.pagecraft.dto;

import java.time.Instant;

public record WorkspaceView(
        Long id,
        String name,
        String description,
        long pageCount,
        Instant createdAt,
        Instant updatedAt
) {
}
