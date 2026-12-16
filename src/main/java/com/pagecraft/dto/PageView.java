package com.pagecraft.dto;

import java.time.Instant;

public record PageView(
        Long id,
        Long workspaceId,
        String title,
        String content,
        Instant createdAt,
        Instant updatedAt
) {
}
