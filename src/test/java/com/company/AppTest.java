package com.company;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AppTest {
    @Test
    void greetReturnsGreeting() {
        assertEquals("Hello, Maven!", new App().greet("Maven"));
    }
}