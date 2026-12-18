package com.pagecraft.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PageAutosaveRequest(
        @NotBlank(message = "Page title is required.")
        @Size(max = 200, message = "Page title cannot exceed 200 characters.")
        String title,

        String content
) {
}
