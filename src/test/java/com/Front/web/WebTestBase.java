package com.Front.web;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import com.Backend.AirportRegistry;
import com.Backend.BackendAirportGateway;
import com.Backend.DemoData;
import com.Backend.PricingService;
import com.Front.service.AccountManager;
import com.Front.service.AirportGateway;
import com.Front.service.BookingService;
import com.Front.service.CheckInService;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Shared setup for every web test: a real WebServer on a free port backed by
 * BackendAirportGateway and DemoData, and a client that keeps cookies like a browser.
 */
abstract class WebTestBase {
    private WebServer server;
    private HttpClient client;
    private String base;

    @BeforeEach
    void startServer() throws Exception {
        AirportRegistry registry = new AirportRegistry();
        DemoData.load(registry);
        AirportGateway gateway = new BackendAirportGateway(registry, new PricingService());

        server = new WebServer(0, new ApiHandler(
                new AccountManager(),
                new BookingService(gateway),
                new CheckInService(gateway),
                gateway));
        server.start();
        base = "http://127.0.0.1:" + server.port();
        client = newBrowser();
    }

    @AfterEach
    void stopServer() { server.stop(); }

    static HttpClient newBrowser() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    }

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

    HttpResponse<String> register(String username) throws Exception {
        return post("/api/register",
                "{\"name\":\"Alex Chen\",\"username\":\"" + username + "\",\"password\":\"longenough1\"}");
    }
}