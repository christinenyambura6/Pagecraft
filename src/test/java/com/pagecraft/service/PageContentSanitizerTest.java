package com.pagecraft.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PageContentSanitizerTest {

    @Test
    void shouldPreserveAllowedRichTextFormatting() {
        String html = "<h2>Security notes</h2>"
                + "<p><strong>Important</strong> information</p>"
                + "<ul><li>Firewalls</li><li>Monitoring</li></ul>";

        String result = PageContentSanitizer.sanitize(html);

        assertTrue(result.contains("<h2>Security notes</h2>"));
        assertTrue(result.contains("<strong>Important</strong>"));
        assertTrue(result.contains("<li>Firewalls</li>"));
    }

    @Test
    void shouldRemoveScriptElements() {
        String html = "<p>Safe content</p>"
                + "<script>alert('xss')</script>";

        String result = PageContentSanitizer.sanitize(html);

        assertTrue(result.contains("Safe content"));
        assertFalse(result.contains("<script"));
        assertFalse(result.contains("alert"));
    }

    @Test
    void shouldRemoveUnsafeEventHandlers() {
        String html = "<p onclick=\"alert('xss')\">Hello</p>";

        String result = PageContentSanitizer.sanitize(html);

        assertTrue(result.contains("Hello"));
        assertFalse(result.contains("onclick"));
    }

    @Test
    void shouldRemoveJavascriptLinks() {
        String html = "<a href=\"javascript:alert('xss')\">Click</a>";

        String result = PageContentSanitizer.sanitize(html);

        assertTrue(result.contains("Click"));
        assertFalse(result.contains("javascript:"));
    }

    @Test
    void shouldPreserveSafeLinks() {
        String html = "<a href=\"https://example.com\" "
                + "title=\"Example\">Visit</a>";

        String result = PageContentSanitizer.sanitize(html);

        assertTrue(result.contains("https://example.com"));
        assertTrue(result.contains("Visit"));
    }

    @Test
    void shouldReturnEmptyStringForNullOrBlankContent() {
        assertEquals("", PageContentSanitizer.sanitize(null));
        assertEquals("", PageContentSanitizer.sanitize("   "));
    }

    @Test
    void shouldPreserveOrdinaryPlainText() {
        assertEquals(
                "My existing notes",
                PageContentSanitizer.sanitize("My existing notes")
        );
    }
}
