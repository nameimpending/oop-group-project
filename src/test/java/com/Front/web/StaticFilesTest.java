package com.Front.web;

import static org.junit.jupiter.api.Assertions.*;

import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;

/** The website files themselves: what is served, and what is not. */
class StaticFilesTest extends WebTestBase {
    @Test
    void servesThePageWithASecurityPolicy() throws Exception {
        HttpResponse<String> page = get("/");
        assertEquals(200, page.statusCode());
        assertTrue(page.headers().firstValue("Content-Type").orElse("").startsWith("text/html"));
        assertTrue(page.body().contains("Airport Program"));
        assertEquals("default-src 'self'", page.headers().firstValue("Content-Security-Policy").orElse(""));
    }

    @Test
    void servesTheStylesheetAndScript() throws Exception {
        // Fails if the files are not in src/main/resources/web, the most common setup mistake.
        HttpResponse<String> css = get("/style.css");
        assertEquals(200, css.statusCode());
        assertTrue(css.headers().firstValue("Content-Type").orElse("").startsWith("text/css"));
        assertEquals(200, get("/app.js").statusCode());
    }

    @Test
    void otherFilesAreNeverServed() throws Exception {
        assertEquals(404, get("/pom.xml").statusCode());
        assertEquals(404, get("/missing.html").statusCode());
    }
}
