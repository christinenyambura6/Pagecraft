package com.pagecraft.dto.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PageForm {

    @NotBlank(message = "Page title is required.")
    @Size(max = 200, message = "Page title cannot exceed 200 characters.")
    private String title;

    private String content;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
