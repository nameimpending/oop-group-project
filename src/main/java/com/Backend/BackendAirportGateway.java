package com.Backend;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import com.Front.service.AirportGateway;

/* The Adapter for the AirportGateway that implements the functions outlined there. */

public final class BackendAirportGateway implements AirportGateway {
    private final AirportRegistry airports;
    private final PricingService pricing;

    public BackendAirportGateway(AirportRegistry airports, PricingService pricing) {
        this.airports = airports;
        this.pricing = pricing;
    }

    @Override
    /* Searches all airports for flights that go from one location to another*/
    public List<Flight> searchFlights(String from, String to, LocalDate day) {
        return airports.getAirports().stream()
                .flatMap(airport -> airport.listFlights().stream())
                .filter(flight -> matches(from, flight.departureLocation.name)
                        && matches(to, flight.arrivalLocation.name)
                        && (day == null || flight.departureTime.toLocalDate().equals(day))
                        && flight.status != Flight.FlightStatus.CANCELLED)
                .toList();
    }

    private static boolean matches(String filter, String actual) {
        return filter == null || filter.isBlank() || actual.equalsIgnoreCase(filter.trim());
    }

    @Override
    public List<Airplane.Seat> availableSeats(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }
        if (flight.plane == null) {
            throw new IllegalArgumentException("Flight must have an airplane");
        }
        return Arrays.stream(flight.plane.seats)
                .flatMap(Arrays::stream)
                .filter(seat -> !seat.reserved && !seat.occupied)
                .toList();
    }

    @Override
    public BigDecimal priceFor(Flight flight, Airplane.Seat seat) {
        return pricing.calculateFare(flight, seat);
    }

    @Override
    public void reserveSeat(Flight flight, Airplane.Seat seat, PassengerId traveler) {
        if (seat.reserved || seat.occupied) {
            throw new IllegalStateException("Seat " + seat.getString() + " is already taken");
        }
        seat.reserved = true;
        seat.inSeat = traveler;
    }

    @Override
    public void releaseSeat(Flight flight, Airplane.Seat seat) {
        seat.reserved = false;
        seat.inSeat = null;
    }

    @Override
    public void checkIn(Flight flight, PassengerId traveler) {
        // Find the current gate that corresponds to the flight
        if (flight == null || flight.departureTerminal == null) {
            throw new IllegalArgumentException("Flight and its departure terminal are required");
        }
        Terminal.Gate currentGate = flight.departureTerminal.gates.stream()
                .filter(gate -> gate.currentFlight == flight)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No gate is assigned to this flight"));
        currentGate.checkIn(traveler);
    }

    @Override
    public String describeFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }

        String departure = flight.departureLocation == null
                ? "Unassigned"
                : flight.departureLocation.name;
        String arrival = flight.arrivalLocation == null
                ? "Unassigned"
                : flight.arrivalLocation.name;
        String departureTerminal = flight.departureTerminal == null
                ? "Unassigned"
                : Integer.toString(flight.departureTerminal.terminalID);
        String arrivalTerminal = flight.arrivalTerminal == null
                ? "Unassigned"
                : Integer.toString(flight.arrivalTerminal.terminalID);
        String airplane = flight.plane == null
                ? "Unassigned"
                : flight.plane.planeName + " (" + flight.plane.rows + "x" + flight.plane.cols + ")";

        return "Flight " + flight.flightNumber
                + " | Status: " + (flight.status == null ? "Unassigned" : flight.status)
                + " | Route: " + departure + " -> " + arrival
                + " | Departs: " + (flight.departureTime == null ? "Unassigned" : flight.departureTime)
                + " (Terminal " + departureTerminal + ")"
                + " | Arrives: " + (flight.arrivalTime == null ? "Unassigned" : flight.arrivalTime)
                + " (Terminal " + arrivalTerminal + ")"
                + " | Airplane: " + airplane;
    }
    //TODO: Tidy the output of these classes up so that the enums are displayed better
    @Override
    public String describeSeat(Airplane.Seat seat) {
        if (seat == null) {
            throw new IllegalArgumentException("Seat cannot be null");
        }

        String position = seat.getString();
        return "Seat " + position
                + " | Class: " + seat.seatClass
                + " | Seat Type: " + seat.seatType;

    }

    // Implement each AirportGateway method here.
}