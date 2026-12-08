package com.Front.web;

import static org.junit.jupiter.api.Assertions.*;

import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;

/** Adding money to the account. */
class DepositApiTest extends WebTestBase {
    @Test
    void depositUpdatesTheBalance() throws Exception {
        register("alexc");
        HttpResponse<String> response = post("/api/deposit", "{\"amount\":\"150.00\"}");
        assertEquals(200, response.statusCode());
        assertEquals("150.00", json(response).get("balance").getAsString());
    }

    @Test
    void textIsRejected() throws Exception {
        register("alexc");
        HttpResponse<String> response = post("/api/deposit", "{\"amount\":\"abc\"}");
        assertEquals(400, response.statusCode());
        assertTrue(json(response).get("error").getAsString().startsWith("Enter a positive amount"));
    }

    @Test
    void negativeAmountsAreRejected() throws Exception {
        register("alexc");
        HttpResponse<String> response = post("/api/deposit", "{\"amount\":\"-5\"}");
        assertEquals(400, response.statusCode());
        assertEquals("Deposit must be positive", json(response).get("error").getAsString());
    }

    @Test
    void depositNeedsALogin() throws Exception {
        assertEquals(401, post("/api/deposit", "{\"amount\":\"10\"}").statusCode());
    }
}
