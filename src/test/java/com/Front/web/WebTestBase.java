package com.Front.web;

import com.Front.service.AccountManager;
import com.Front.service.BookingService;
import com.Front.service.CheckInService;
import com.Front.support.FakeGateway;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/**
 * Shared setup for every web test: a real WebServer on a free port with a fake backend,
 * and a client that keeps cookies like a browser. Each test class extends this.
 */
abstract class WebTestBase {
    private WebServer server;
    private HttpClient client;
    private String base;

    @BeforeEach
    void startServer() throws Exception {
        FakeGateway gateway = new FakeGateway();
        server = new WebServer(0, new ApiHandler(new AccountManager(), new BookingService(gateway),
                new CheckInService(gateway), gateway));       // port 0 = let the OS pick a free one
        server.start();
        base = "http://127.0.0.1:" + server.port();
        client = newBrowser();
    }

    @AfterEach
    void stopServer() { server.stop(); }

    /** A client with an empty cookie jar, i.e. nobody logged in. */
    static HttpClient newBrowser() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    }

    /** Swap to a fresh browser, like opening a private window. */
    void useFreshBrowser() { client = newBrowser(); }

    HttpResponse<String> get(String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(base + path)).GET().build(), BodyHandlers.ofString());
    }

    HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/json").POST(BodyPublishers.ofString(json)).build();
        return client.send(request, BodyHandlers.ofString());
    }

    static JsonObject json(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    /** Registers (and so logs in) a user whose password is "longenough1". */
    HttpResponse<String> register(String username) throws Exception {
        return post("/api/register",
                "{\"name\":\"Alex Chen\",\"username\":\"" + username + "\",\"password\":\"longenough1\"}");
    }
}
