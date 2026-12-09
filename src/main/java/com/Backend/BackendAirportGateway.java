package com.Backend;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import com.Front.service.AirportGateway;

/** This is a class that uses the Adapter design pattern to implement functionality that is used in the front end.
 * The backend and frontend communicate between eachother through this function to keep data formatting consistent.
 * Contains various functions for listing data and allowing passengers to check in to flights.*/
public final class BackendAirportGateway implements AirportGateway {
    private final AirportRegistry airports;
    private final PricingService pricing;

    /**
     * Creates a gateway backed by an airport registry and fare calculator.
     *
     * @param airports registry used to search flights
     * @param pricing service used to calculate fares
     */
    public BackendAirportGateway(AirportRegistry airports, PricingService pricing) {
        this.airports = airports;
        this.pricing = pricing;
    }

    /**
     * Searches registered flights by departure name, arrival name, and an optional departure date.
     * Null or blank location filters match any location. Canceled flights are excluded from search.
     *
     * @param from departure location name, or {@code null} or blank for any
     * @param to arrival location name, or {@code null} or blank for any
     * @param day departure date, or {@code null} for any date
     * @return matching flights
     */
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

    /**
     * Checks whether a location name satisfies an optional text filter.
     *
     * @param filter requested name, or {@code null} or blank to match any name
     * @param actual actual location name
     * @return {@code true} if the filter is empty or matches without regard to case
     */
    private static boolean matches(String filter, String actual) {
        return filter == null || filter.isBlank() || actual.equalsIgnoreCase(filter.trim());
    }

    /**
     * Lists seats that are neither reserved nor occupied on a flight's airplane.
     *
     * @param flight flight whose airplane is checked
     * @return available seats
     * @throws IllegalArgumentException if the flight is {@code null} or has no airplane
     */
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

    /**
     * Calculates the fare for a seat on a flight.
     *
     * @param flight flight being priced
     * @param seat seat being priced
     * @return calculated fare
     * @throws IllegalArgumentException if the flight, seat, or seat class is invalid
     */
    @Override
    public BigDecimal priceFor(Flight flight, Airplane.Seat seat) {
        return pricing.calculateFare(flight, seat);
    }

    /**
     * Reserves a seat for a traveler.
     *
     * @param flight flight associated with the reservation; its association with the seat is not checked
     * @param seat seat to reserve
     * @param traveler traveler identifier stored in the seat; {@code null} is not rejected
     * @throws NullPointerException if {@code seat} is {@code null}
     * @throws IllegalStateException if the seat is already reserved or occupied
     */
    @Override
    public void reserveSeat(Flight flight, Airplane.Seat seat, PassengerId traveler) {
        if (seat.reserved || seat.occupied) {
            throw new IllegalStateException("Seat " + seat.getString() + " is already taken");
        }
        seat.reserved = true;
        seat.inSeat = traveler;
    }

    /**
     * Clears a seat's reservation and assigned traveler.
     *
     * @param flight flight associated with the reservation; it is not checked by this method
     * @param seat seat to release
     * @throws NullPointerException if {@code seat} is {@code null}
     */
    @Override
    public void releaseSeat(Flight flight, Airplane.Seat seat) {
        seat.reserved = false;
        seat.inSeat = null;
    }

    /**
     * Adds a traveler to the waiting room of the gate assigned to a flight.
     *
     * @param flight flight to check in for
     * @param traveler traveler identifier to check in
     * @throws IllegalArgumentException if the flight or departure terminal is missing
     *                                  or the traveler is already in the waiting room
     * @throws IllegalStateException if no gate is assigned to the flight
     */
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

    /**
     * Formats a flight's route, status, schedule, terminals, and airplane for display.
     *
     * @param flight flight to describe
     * @return formatted flight description
     * @throws IllegalArgumentException if {@code flight} is {@code null}
     */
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
    /**
     * Formats a seat's label, travel class, and seat type for display.
     *
     * @param seat seat to describe
     * @return formatted seat description
     * @throws IllegalArgumentException if {@code seat} is {@code null}
     */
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