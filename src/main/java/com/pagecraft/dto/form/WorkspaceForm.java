package com.pagecraft.dto.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class WorkspaceForm {

    @NotBlank(message = "Workspace name is required.")
    @Size(max = 120, message = "Workspace name cannot exceed 120 characters.")
    private String name;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters.")
    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
