package com.Front.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.Backend.Airplane.Seat;
import com.Backend.Flight;
import com.Backend.PassengerId;

/**
 * Boundary interface isolating the frontend services and UI layers from backend
 * flight, seating, pricing, and gate check-in implementations.
 *
 * <p>Implementations translate front-end requests and {@link PassengerId}
 * references into backend operations and throw runtime exceptions when an action
 * is invalid or cannot be completed[cite: 8, 22].
 */
public interface AirportGateway {

    /**
     * Finds flights matching the optional origin, destination, and departure date.
     *
     * @param from optional origin name; blank or {@code null} may match any origin
     * @param to optional destination name; blank or {@code null} may match any destination
     * @param day optional departure date; {@code null} may match any date
     * @return matching flights (never {@code null})
     */
    List<Flight> searchFlights(String from, String to, LocalDate day);

    /**
     * Lists seats currently open for reservation on the given flight.
     *
     * @param flight target flight
     * @return available seats on {@code flight}
     */
    List<Seat> availableSeats(Flight flight);

    /**
     * Computes the ticket price for a specific seat on a flight.
     *
     * @param flight target flight
     * @param seat candidate seat
     * @return calculated fare amount
     */
    BigDecimal priceFor(Flight flight, Seat seat);

    /**
     * Reserves {@code seat} on {@code flight} for {@code traveler}.
     *
     * @throws RuntimeException if the seat is already taken or unavailable
     */
    void reserveSeat(Flight flight, Seat seat, PassengerId traveler); // throws if the seat is taken
    
    /**
     * Releases a previously reserved seat on {@code flight}.
     */
    void releaseSeat(Flight flight, Seat seat);

    /**
     * Checks {@code traveler} in for {@code flight}, resolving seat/gate details
     * on the backend side.
     */
    void checkIn(Flight flight, PassengerId traveler);                // backend finds the seat itself

    /**
     * Formats a human-readable summary of {@code flight} for UI display.
     */
    String describeFlight(Flight flight); // display text, so the menu never reads backend fields
    
    /**
     * Formats a human-readable label for {@code seat} for UI display.
     */
    String describeSeat(Seat seat);
}