package com.Backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/* Master class for the airport software, contains all different registered physical airports inside of it. */
public class AirportRegistry {
    private final List<Airport> airports = new ArrayList<>();
    private final List<Airplane> airplanes = new ArrayList<>(); //Airplanes registered in the system

    public void addAirport(Airport airport) {
        if (airport == null) {
            throw new IllegalArgumentException("Airport cannot be null");
        }
        if (airports.stream().anyMatch(existing -> existing.iataCode.equals(airport.iataCode))) {
            throw new IllegalArgumentException("An Airport with this IATA code already exists");
        }
        airports.add(airport);
    }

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

    public Optional<Airplane> findAirplaneById(int id) {
        return airplanes.stream()
                .filter(airplane -> airplane.getId() == id)
                .findFirst();
    }

    public List<Airplane> getAirplanes() {
        return List.copyOf(airplanes);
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
