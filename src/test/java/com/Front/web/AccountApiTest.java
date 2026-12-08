package com.Front.web;

import static org.junit.jupiter.api.Assertions.*;

import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;

/** Registering, logging in and out, and the session cookie. */
class AccountApiTest extends WebTestBase {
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
        useFreshBrowser();
        HttpResponse<String> response = post("/api/login", "{\"username\":\"alexc\",\"password\":\"nope-nope-1\"}");
        assertEquals(401, response.statusCode());
        assertEquals("Wrong username or password.", json(response).get("error").getAsString());
    }

    @Test
    void loginWithTheRightPasswordWorks() throws Exception {
        register("alexc");
        useFreshBrowser();
        assertEquals(200, post("/api/login", "{\"username\":\"alexc\",\"password\":\"longenough1\"}").statusCode());
        assertEquals(200, get("/api/me").statusCode());
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        register("alexc");
        assertEquals(200, post("/api/logout", "{}").statusCode());
        assertEquals(401, get("/api/me").statusCode());
    }
}
