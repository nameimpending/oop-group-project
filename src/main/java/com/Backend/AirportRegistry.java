package com.Backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The AirportRegistry stores all the registered Airports that the program uses.
 * It is loaded on startup from the airport data file using the AdminPanel functions.
 * Contains a list of Airports and Airplanes that are used to hold all other classes.*/
public class AirportRegistry {
    private final List<Airport> airports = new ArrayList<>();
    private final List<Airplane> airplanes = new ArrayList<>(); //Airplanes registered in the system

    /**
     * Registers an airport, requiring a unique IATA code.
     *
     * @param airport airport to register
     * @throws IllegalArgumentException if {@code airport} is {@code null} or its IATA code is already registered
     */
    public void addAirport(Airport airport) {
        if (airport == null) {
            throw new IllegalArgumentException("Airport cannot be null");
        }
        if (airports.stream().anyMatch(existing -> existing.iataCode.equals(airport.iataCode))) {
            throw new IllegalArgumentException("An Airport with this IATA code already exists");
        }
        airports.add(airport);
    }

    /**
     * Registers an airplane, requiring a unique positive identifier.
     *
     * @param airplane airplane to register
     * @throws IllegalArgumentException if {@code airplane} is {@code null}, has a nonpositive ID,
     *                                  or its ID is already registered
     */
    public void addAirplane(Airplane airplane) {
        if (airplane == null) {
            throw new IllegalArgumentException("Airplane cannot be null");
        }
        if (airplane.getId() <= 0) {
            throw new IllegalArgumentException("Airplane ID must be positive");
        }
        if (airplanes.stream().anyMatch(existing -> existing.getId() == airplane.getId())) {
            throw new IllegalArgumentException("An airplane with this ID already exists");
        }
        airplanes.add(airplane);
    }

    /**
     * Finds a registered airplane by identifier.
     *
     * @param id airplane identifier
     * @return the matching airplane, or empty if none is registered
     */
    public Optional<Airplane> findAirplaneById(int id) {
        return airplanes.stream()
                .filter(airplane -> airplane.getId() == id)
                .findFirst();
    }

    /**
     * Returns an unmodifiable snapshot of registered airplanes.
     *
     * @return registered airplanes
     */
    public List<Airplane> getAirplanes() {
        return List.copyOf(airplanes);
    }


    /**
     * Finds an airport by IATA code using an exact, case-sensitive comparison.
     *
     * @param code IATA code to search for; {@code null} returns empty
     * @return the matching airport, or empty if none is registered
     */
    public Optional<Airport> findByIataCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return airports.stream()
                .filter(airport -> code.equals(airport.iataCode))
                .findFirst();
    }

    /**
     * Returns an unmodifiable snapshot of registered airports.
     *
     * @return registered airports
     */
    public List<Airport> getAirports() {
        return List.copyOf(airports);
    }
}
