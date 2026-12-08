package com.Front.web;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** How the API reacts to requests that make no sense. */
class RequestHandlingTest extends WebTestBase {
    @Test
    void unknownRouteIsNotFound() throws Exception {
        assertEquals(404, get("/api/nope").statusCode());
    }

    @Test
    void malformedJsonIsABadRequest() throws Exception {
        assertEquals(400, post("/api/login", "{broken").statusCode());
    }

    @Test
    void wrongMethodForARouteIsNotFound() throws Exception {
        assertEquals(404, get("/api/login").statusCode());       // login only accepts POST
    }
}
