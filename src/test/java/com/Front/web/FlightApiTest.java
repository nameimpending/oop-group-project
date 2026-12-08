package com.Front.web;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/** Searching, booking and tickets. The fake backend has no flights, so these cover the edges. */
class FlightApiTest extends WebTestBase {
    @Test
    void searchWithNoMatchesReturnsAnEmptyList() throws Exception {
        HttpResponse<String> response = get("/api/flights?from=Toronto&to=Vancouver&date=2026-12-25");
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
    void anUnknownFlightIsNotFound() throws Exception {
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
}
