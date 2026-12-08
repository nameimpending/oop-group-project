package com.Front.web;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

/**
 * Serves static front-end assets ({@code .html}, {@code .css}, {@code .js}) from
 * a classpath directory while blocking directory traversal and unlisted file types
 * with {@code 404 Not Found}[cite: 18].
 */
class StaticHandler implements HttpHandler {
    // The allow-list: a file type missing here gets a 404, so no stray file can leak.
    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8");

    private final String root; // classpath folder, e.g. "/web"

    StaticHandler(String root) { this.root = root; }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        String type = TYPES.get(path.substring(path.lastIndexOf('.') + 1));

        // A null stream (unknown type, '..' in the path, or missing file) simply means 404.
        try (InputStream in = (type == null || path.contains("..")) ? null : getClass().getResourceAsStream(root + path)) {
            if (in == null) { send(ex, 404, "text/plain; charset=utf-8", "Not found".getBytes(StandardCharsets.UTF_8)); return; }
            send(ex, 200, type, in.readAllBytes());
        }
    }

    private static void send(HttpExchange ex, int status, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        // Only our own files may load: blocks injected scripts and outside requests.
        ex.getResponseHeaders().set("Content-Security-Policy", "default-src 'self'");
        ex.sendResponseHeaders(status, body.length);
        try (OutputStream out = ex.getResponseBody()) { out.write(body); }
    }
}
