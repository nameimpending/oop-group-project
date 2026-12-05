package com.Backend;

import java.util.List;

public class Airport {
    // Class that holds all terminals.
    String airportName;
    String iataCode; // Must be a 3-letter code
    List<Terminal> terminals;
    List<Runway> runways;
    List<Flight> flights;

    public Airport(String newName, String newCode) {
        //TODO: Don't allow code to be duplicate
        airportName = newName;
        iataCode = newCode;
    }
    public class Runway {
        //This class only needs to be used when checking what runways are free
        private String runwayId;
        private float length;
        private boolean isOccupied;
        private Flight currentFlight;
    }

    public void addFlight(Flight newFlight) {
        flights.add(newFlight);
    }

    public void listFlights() {

    }

    public void addTerminal(Terminal terminal) {

    }

    public void addRunway(Runway runway) {

    }

}
