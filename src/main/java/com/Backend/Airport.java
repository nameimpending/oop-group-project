package com.Backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Airport {
    // Class that holds all terminals.
    String airportName;
    String iataCode; // Must be a 3-letter code
    List<Terminal> terminals = new ArrayList<>();
    List<Runway> runways = new ArrayList<>();
    List<Flight> flights = new ArrayList<>();
    Location airportLocation;

    public Airport(String newName, String newCode, Location newLocation){
        if (newCode == null || !newCode.matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException("IATA code must be exactly three letters");
        }
        airportName = newName;
        iataCode = newCode.toUpperCase(Locale.ROOT);
        airportLocation = newLocation;
        //TODO: Make sure user creates at least one runway

    }
    public class Runway {
        //This class only needs to be used when checking what runways are free
        private final int runwayId;
        private final float length;
        private Flight currentFlight;

        public Runway(int id, float len) {
            runwayId = id;
            length = len;
        }

        public int getId() {
            return runwayId;
        }

        public float getLength() {
            return length;
        }

        void occupyRunway(Flight flight) {
            if (flight == null) throw new IllegalArgumentException("Flight cannot be null");
            if (isOccupied()) throw new IllegalStateException("Runway is occupied");

            currentFlight = flight;
        }

        boolean isOccupied() {
            return currentFlight != null;
        }

        void releaseRunway(Flight flight) {
            if (flight == null || currentFlight != flight) {
                throw new IllegalStateException("This flight does not occupy the runway");
            }

            currentFlight = null;
        }
    }

    public Runway findAvailableRunway(float requiredLength) {
        return runways.stream()
                .filter(runway -> !runway.isOccupied() && runway.length >= requiredLength)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No suitable runway is available"));
    }

    public void addFlight(Flight newFlight) {
        if (newFlight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }
        if (flights.stream().anyMatch(existing -> existing.flightNumber == newFlight.flightNumber)) {
            throw new IllegalArgumentException("Terminal ID already exists at this airport");
        }
        flights.add(newFlight);
    }

    /* Return a read only list of the flight list */
    public List<Flight> listFlights() {
        return List.copyOf(flights);
    }

    public void addTerminal(Terminal terminal) {
        if (terminal == null) {
            throw new IllegalArgumentException("Terminal cannot be null");
        }
        if (terminal.terminalID <= 0) {
            throw new IllegalArgumentException("Terminal ID must be positive");
        }
        if (terminals.stream().anyMatch(existing -> existing.terminalID == terminal.terminalID)) {
            throw new IllegalArgumentException("Terminal ID already exists at this airport");
        }
        terminals.add(terminal);
    }

    public void addRunway(Runway runway) {
        if (runway == null) {
            throw new IllegalArgumentException("Runway cannot be null");
        }
        if (runway.runwayId <= 0) {
            throw new IllegalArgumentException("Runway ID must be positive");
        }
        if (runway.length <= 0 || !Float.isFinite(runway.length)) {
            throw new IllegalArgumentException("Runway length must be a positive finite number");
        }
        if (runways.stream().anyMatch(existing -> existing.runwayId == runway.runwayId)) {
            throw new IllegalArgumentException("Runway ID already exists at this airport");
        }
        runways.add(runway);
    }

}
