package com.Backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The airport class can be used as a point for airplanes to take off from.
 * Flights can be booked between two airports.
 * Airports have a set location on the planet provided through coordinates*/
public class Airport {
    // Class that holds all terminals.
    String airportName;
    String iataCode; // Must be a 3-letter code
    List<Terminal> terminals = new ArrayList<>();
    List<Runway> runways = new ArrayList<>();
    List<Flight> flights = new ArrayList<>();
    Location airportLocation;

    /**
     * Creates an airport and normalizes its IATA code to uppercase.
     *
     * @param newName airport name
     * @param newCode three-letter IATA code
     * @param newLocation airport location
     * @throws IllegalArgumentException if {@code newCode} is not three letters
     */
    public Airport(String newName, String newCode, Location newLocation){
        if (newCode == null || !newCode.matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException("IATA code must be exactly three letters");
        }
        airportName = newName;
        iataCode = newCode.toUpperCase(Locale.ROOT);
        airportLocation = newLocation;


    }
    /** The runway class is used to dock airplanes when preparing for a flight.
     * It has a set length that can be checked against to see if it is suitable for a plane.*/
    public static class Runway {
        //This class only needs to be used when checking what runways are free
        private final int runwayId;
        private final float length;
        private Flight currentFlight;

        /**
         * Creates a runway.
         *
         * @param id runway identifier
         * @param len runway length in meters
         */
        public Runway(int id, float len) {
            runwayId = id;
            length = len;
        }

        /**
         * Returns this runway's identifier.
         *
         * @return runway identifier
         */
        public int getId() {
            return runwayId;
        }

        /**
         * Returns this runway's length in meters.
         *
         * @return runway length
         */
        public float getLength() {
            return length;
        }

        /**
         * Assigns the runway to a flight.
         *
         * @param flight flight to assign
         * @throws IllegalArgumentException if {@code flight} is {@code null}
         * @throws IllegalStateException if the runway is already occupied
         */
        void occupyRunway(Flight flight) {
            if (flight == null) throw new IllegalArgumentException("Flight cannot be null");
            if (isOccupied()) throw new IllegalStateException("Runway is occupied");

            currentFlight = flight;
        }

        /**
         * Reports whether a flight currently occupies this runway.
         *
         * @return {@code true} if occupied; otherwise {@code false}
         */
        boolean isOccupied() {
            return currentFlight != null;
        }

        /**
         * Releases this runway from the flight currently assigned to it.
         *
         * @param flight flight expected to occupy the runway
         * @throws IllegalStateException if {@code flight} is {@code null} or does not occupy this runway
         */
        void releaseRunway(Flight flight) {
            if (flight == null || currentFlight != flight) {
                throw new IllegalStateException("This flight does not occupy the runway");
            }

            currentFlight = null;
        }
    }

    /**
     * Finds the first unoccupied runway that meets the required length.
     *
     * @param requiredLength minimum runway length in meters
     * @return a suitable available runway
     * @throws IllegalStateException if no suitable runway is available
     */
    public Runway findAvailableRunway(float requiredLength) {
        return runways.stream()
                .filter(runway -> !runway.isOccupied() && runway.length >= requiredLength)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No suitable runway is available"));
    }

    /**
     * Adds a flight to this airport.
     *
     * @param newFlight flight to add
     * @throws IllegalArgumentException if the flight is {@code null} or its number is already used here
     */
    public void addFlight(Flight newFlight) {
        if (newFlight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }
        if (flights.stream().anyMatch(existing -> existing.flightNumber == newFlight.flightNumber)) {
            throw new IllegalArgumentException("Terminal ID already exists at this airport");
        }
        flights.add(newFlight);
    }

    /**
     * Returns an unmodifiable snapshot of this airport's flights.
     *
     * @return the flights registered at this airport
     */
    public List<Flight> listFlights() {
        return List.copyOf(flights);
    }

    /**
     * Adds a terminal with a unique positive identifier.
     *
     * @param terminal terminal to add
     * @throws IllegalArgumentException if the terminal is {@code null}, has a nonpositive ID,
     *                                  or duplicates an existing terminal ID
     */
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

    /**
     * Adds a runway with a unique positive identifier and positive finite length.
     *
     * @param runway runway to add
     * @throws IllegalArgumentException if the runway is {@code null}, has an invalid ID or length,
     *                                  or duplicates an existing runway ID
     */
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
