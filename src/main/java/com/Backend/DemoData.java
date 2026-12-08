package com.Backend;

import java.time.LocalDate;
import java.time.LocalDateTime;



//temp file delete it whenever



public final class DemoData {
    private DemoData() {}

    public static void load(AirportRegistry registry) {
        if (!registry.getAirports().isEmpty()) {
            return;
        }

        Airport toronto = airport("Toronto Pearson", "YYZ", "Toronto", 43.6777, -79.6248, 2, 2);
        Airport vancouver = airport("Vancouver International", "YVR", "Vancouver", 49.1967, -123.1815, 2, 2);
        Airport montreal = airport("Montreal Trudeau", "YUL", "Montreal", 45.4706, -73.7408, 1, 1);
        Airport calgary = airport("Calgary International", "YYC", "Calgary", 51.1215, -114.0133, 1, 1);

        registry.addAirport(toronto);
        registry.addAirport(vancouver);
        registry.addAirport(montreal);
        registry.addAirport(calgary);

        schedule(registry, toronto, vancouver, 101,
                LocalDate.of(2026, 12, 20).atTime(9, 0),
                LocalDate.of(2026, 12, 20).atTime(11, 30),
                1, "Plane-101", 12, 6, 0);

        schedule(registry, vancouver, toronto, 102,
                LocalDate.of(2026, 12, 20).atTime(13, 0),
                LocalDate.of(2026, 12, 20).atTime(20, 30),
                2, "Plane-102", 12, 6, 0);

        schedule(registry, toronto, montreal, 103,
                LocalDate.of(2026, 12, 21).atTime(8, 0),
                LocalDate.of(2026, 12, 21).atTime(9, 15),
                3, "Plane-103", 10, 4, 0);

        schedule(registry, montreal, toronto, 104,
                LocalDate.of(2026, 12, 21).atTime(17, 0),
                LocalDate.of(2026, 12, 21).atTime(18, 15),
                4, "Plane-104", 10, 4, 0);

        schedule(registry, toronto, calgary, 105,
                LocalDate.of(2026, 12, 22).atTime(10, 30),
                LocalDate.of(2026, 12, 22).atTime(13, 0),
                5, "Plane-105", 12, 6, 1);

        schedule(registry, calgary, vancouver, 106,
                LocalDate.of(2026, 12, 22).atTime(15, 0),
                LocalDate.of(2026, 12, 22).atTime(15, 45),
                6, "Plane-106", 10, 4, 0);
    }

    private static Airport airport(String name, String iata, String city,
                                   double lat, double lon, int terminalCount, int gatesPerTerminal) {
        Airport airport = new Airport(name, iata, new Location(city, lat, lon));
        for (int t = 1; t <= terminalCount; t++) {
            airport.addTerminal(new Terminal(t, gatesPerTerminal));
        }
        Airport.Runway runway = airport.new Runway(1, 3000f);
        airport.addRunway(runway);
        return airport;
    }

    private static void schedule(AirportRegistry registry, Airport dep, Airport arr,
                                 int flightNumber, LocalDateTime departs, LocalDateTime arrives,
                                 int planeId, String planeName, int rows, int cols, int gateIndex) {
        Airplane plane = new Airplane(planeId, planeName, rows, cols);
        registry.addAirplane(plane);

        Terminal depTerminal = dep.terminals.get(0);
        Terminal arrTerminal = arr.terminals.get(0);

        Flight flight = new Flight.Builder()
                .plane(plane)
                .route(dep.airportLocation, arr.airportLocation)
                .times(departs, arrives)
                .terminals(depTerminal, arrTerminal)
                .flightNumber(flightNumber)
                .build();

        depTerminal.gates.get(gateIndex).currentFlight = flight;
        dep.addFlight(flight);
    }
}