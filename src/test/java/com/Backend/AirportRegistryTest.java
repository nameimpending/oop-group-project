package com.Backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    void airportRequiresThreeLetterIataCodeAndNormalizesItToUppercase() {
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Test Airport", "TS", new Location("Test City", 0, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> new Airport("Test Airport", "T1T", new Location("Test City", 0, 0)));

        Airport airport = new Airport("Test Airport", "tst", new Location("Test City", 0, 0));
        assertEquals("TST", airport.iataCode);
    }

    @Test
    void addAirplaneRegistersAndFindsAirplaneById() {
        AirportRegistry registry = new AirportRegistry();
        Airplane airplane = new Airplane(1, "Test Plane", 10, 4);

        registry.addAirplane(airplane);

        assertSame(airplane, registry.findAirplaneById(airplane.getId()).orElseThrow());
        assertEquals(java.util.List.of(airplane), registry.getAirplanes());
    }

    @Test
    void addAirplaneRejectsNullNonpositiveAndDuplicateIds() {
        AirportRegistry registry = new AirportRegistry();
        Airplane airplane = new Airplane(1, "Test Plane", 10, 4);
        registry.addAirplane(airplane);

        assertThrows(IllegalArgumentException.class, () -> registry.addAirplane(null));
        assertThrows(IllegalArgumentException.class,
                () -> registry.addAirplane(new Airplane(0, "Invalid Plane", 10, 4)));
        assertThrows(IllegalArgumentException.class,
                () -> registry.addAirplane(new Airplane(1, "Duplicate Plane", 10, 4)));
    }
}
