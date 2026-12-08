package com.Backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/* Master class for the airport software, contains all different registered physical airports inside of it. */
public class AirportRegistry {
    private final List<Airport> airports = new ArrayList<>();

    public void addAirport(Airport airport) {
        if (airport == null) {
            throw new IllegalArgumentException("Airport cannot be null");
        }
        if (airports.stream().anyMatch(existing -> existing.iataCode.equals(airport.iataCode))) {
            throw new IllegalArgumentException("An Airport with this IATA code already exists");
        }
        airports.add(airport);
    }

    public Optional<Airport> findByIataCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return airports.stream()
                .filter(airport -> code.equals(airport.iataCode))
                .findFirst();
    }

    public List<Airport> getAirports() {
        return List.copyOf(airports);
    }
}
