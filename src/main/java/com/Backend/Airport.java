package com.Backend;

import java.util.ArrayList;
import java.util.List;

public class Airport {
    // Class that holds all terminals.
    String airportName;
    String iataCode; // Must be a 3-letter code
    List<Terminal> terminals = new ArrayList<>();
    List<Runway> runways = new ArrayList<>();
    List<Flight> flights = new ArrayList<>();

    public Airport(String newName, String newCode){
        airportName = newName;
        iataCode = newCode;
        //TODO: Make sure user creates at least one runway

    }
    public class Runway {
        //This class only needs to be used when checking what runways are free
        private int runwayId;
        private float length;
        private boolean isOccupied = false;
        private Flight currentFlight;

        public Runway(int id, float len) {
            runwayId = id;
            length = len;
        }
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
