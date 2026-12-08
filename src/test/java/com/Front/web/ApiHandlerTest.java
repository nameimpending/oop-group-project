package com.Front.web;

import static org.junit.jupiter.api.Assertions.*;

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
import org.junit.jupiter.api.Test;

/**
 * Real HTTP against a real WebServer on a free port, with a fake backend.
 * The client keeps cookies, like a browser, so login sessions work across requests.
 */
class ApiHandlerTest {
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
        client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    }

    @AfterEach
    void stopServer() { server.stop(); }

    // ---- helpers ----

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(base + path)).GET().build(), BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/json").POST(BodyPublishers.ofString(json)).build();
        return client.send(request, BodyHandlers.ofString());
    }

    private static JsonObject json(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private HttpResponse<String> register(String username) throws Exception {
        return post("/api/register",
                "{\"name\":\"Alex Chen\",\"username\":\"" + username + "\",\"password\":\"longenough1\"}");
    }

    // ---- accounts and sessions ----

    @Test
    void meIsUnauthorizedBeforeLogin() throws Exception {
        assertEquals(401, get("/api/me").statusCode());
    }

    @Test
    void registeringLogsInAndSetsAHardenedCookie() throws Exception {
        HttpResponse<String> response = register("alexc");
        assertEquals(200, response.statusCode());
        assertEquals("Alex Chen", json(response).get("name").getAsString());

        String cookie = response.headers().firstValue("Set-Cookie").orElseThrow();
        assertTrue(cookie.contains("HttpOnly") && cookie.contains("SameSite=Strict"), cookie);

        assertEquals(200, get("/api/me").statusCode());          // the session cookie works afterwards
    }

    @Test
    void passwordNeverComesBackInResponses() throws Exception {
        assertFalse(register("alexc").body().contains("longenough1"));
    }

    @Test
    void badUsernameIsRejectedWithTheRuleInTheMessage() throws Exception {
        HttpResponse<String> response = register("a b");
        assertEquals(400, response.statusCode());
        assertTrue(json(response).get("error").getAsString().startsWith("Username must be"));
    }

    @Test
    void duplicateUsernameIsRejected() throws Exception {
        register("alexc");
        HttpResponse<String> second = register("ALEXC");
        assertEquals(400, second.statusCode());
        assertEquals("Username already taken", json(second).get("error").getAsString());
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        register("alexc");
        client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();   // a fresh browser
        HttpResponse<String> response = post("/api/login", "{\"username\":\"alexc\",\"password\":\"nope-nope-1\"}");
        assertEquals(401, response.statusCode());
        assertEquals("Wrong username or password.", json(response).get("error").getAsString());
    }

    @Test
    void loginWithTheRightPasswordWorks() throws Exception {
        register("alexc");
        client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
        assertEquals(200, post("/api/login", "{\"username\":\"alexc\",\"password\":\"longenough1\"}").statusCode());
        assertEquals(200, get("/api/me").statusCode());
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        register("alexc");
        assertEquals(200, post("/api/logout", "{}").statusCode());
        assertEquals(401, get("/api/me").statusCode());
    }

    // ---- money ----

    @Test
    void depositUpdatesTheBalance() throws Exception {
        register("alexc");
        HttpResponse<String> response = post("/api/deposit", "{\"amount\":\"150.00\"}");
        assertEquals(200, response.statusCode());
        assertEquals("150.00", json(response).get("balance").getAsString());
    }

    @Test
    void depositRejectsTextAndNonPositiveAmounts() throws Exception {
        register("alexc");
        HttpResponse<String> text = post("/api/deposit", "{\"amount\":\"abc\"}");
        assertEquals(400, text.statusCode());
        assertTrue(json(text).get("error").getAsString().startsWith("Enter a positive amount"));

        HttpResponse<String> negative = post("/api/deposit", "{\"amount\":\"-5\"}");
        assertEquals(400, negative.statusCode());
        assertEquals("Deposit must be positive", json(negative).get("error").getAsString());
    }

    @Test
    void depositNeedsALogin() throws Exception {
        assertEquals(401, post("/api/deposit", "{\"amount\":\"10\"}").statusCode());
    }

    // ---- flights and tickets ----

    @Test
    void searchWithNoMatchesReturnsAnEmptyList() throws Exception {
        HttpResponse<String> response = get("/api/flights?from=Toronto&to=Vancouver&date=2026-12-20");
        assertEquals(200, response.statusCode());
        assertEquals("[]", response.body());
    }

    @Test
    void searchRejectsABadDate() throws Exception {
        HttpResponse<String> response = get("/api/flights?from=a&to=b&date=12/20");
        assertEquals(400, response.statusCode());
        assertTrue(json(response).get("error").getAsString().startsWith("Use the format"));
    }

    @Test
    void bookingNeedsALogin() throws Exception {
        assertEquals(401, post("/api/book", "{\"flightId\":\"1\",\"seat\":\"1A\"}").statusCode());
    }

    @Test
    void bookingAnUnknownFlightIsNotFound() throws Exception {
        register("alexc");
        assertEquals(404, post("/api/book", "{\"flightId\":\"99\",\"seat\":\"1A\"}").statusCode());
        assertEquals(404, get("/api/seats?flight=99").statusCode());
    }

    @Test
    void newPassengerHasNoTickets() throws Exception {
        register("alexc");
        assertEquals("[]", get("/api/tickets").body());
    }

    @Test
    void cancellingAnUnknownTicketIsRejected() throws Exception {
        register("alexc");
        assertEquals(400, post("/api/tickets/cancel", "{\"code\":\"DEADBEEF\"}").statusCode());
    }

    // ---- request handling ----

    @Test
    void unknownRouteIsNotFound() throws Exception {
        assertEquals(404, get("/api/nope").statusCode());
    }

    @Test
    void malformedJsonIsABadRequest() throws Exception {
        assertEquals(400, post("/api/login", "{broken").statusCode());
    }

    // ---- static files ----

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
