package com.pagecraft.service;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.jsoup.nodes.Document;

public final class PageContentSanitizer {

    private static final Safelist ALLOWED_CONTENT = Safelist.none()
            .addTags(
                    "p", "br", "strong", "b", "em", "i", "u", "s",
                    "h1", "h2", "h3", "ul", "ol", "li",
                    "blockquote", "pre", "code", "a", "hr"
            )
            .addAttributes("a", "href", "title")
            .addProtocols("a", "href", "http", "https", "mailto");

    private PageContentSanitizer() {
    }

    public static String sanitize(String content) {
        if (content == null || content.isBlank()) {
            return "";
        }

        Document.OutputSettings outputSettings =
                new Document.OutputSettings().prettyPrint(false);

        return Jsoup.clean(content, "", ALLOWED_CONTENT, outputSettings);
    }
}
