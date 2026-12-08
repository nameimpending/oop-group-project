package com.Backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class AirportRegistryTest {
    @Test
    void findByIataCodeReturnsMatchingAirport() {
        AirportRegistry registry = new AirportRegistry();
        Airport airport = new Airport("Test Airport", "TST", new Location("Test City", 0, 0));
        registry.addAirport(airport);

        assertSame(airport, registry.findByIataCode("TST").orElseThrow());
    }

    @Test
    void findByIataCodeReturnsEmptyWhenCodeIsUnknownOrNull() {
        AirportRegistry registry = new AirportRegistry();
        registry.addAirport(new Airport("Test Airport", "TST", new Location("Test City", 0, 0)));

        assertEquals(java.util.Optional.empty(), registry.findByIataCode("UNK"));
        assertEquals(java.util.Optional.empty(), registry.findByIataCode(null));
    }
}
