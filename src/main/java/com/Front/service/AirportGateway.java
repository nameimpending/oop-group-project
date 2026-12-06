package com.Front.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.Backend.Airplane.Seat;
import com.Backend.Flight;
import com.Backend.PassengerId;

/**
 * Everything the front half needs from the backend, in one place.
 * Services and the menu depend on this interface only, so backend changes
 * are absorbed by a single adapter class.
 */
public interface AirportGateway {
    List<Flight> searchFlights(String from, String to, LocalDate day);
    List<Seat> availableSeats(Flight flight);
    BigDecimal priceFor(Flight flight, Seat seat);

    void reserveSeat(Flight flight, Seat seat, PassengerId traveler); // throws if the seat is taken
    void releaseSeat(Flight flight, Seat seat);
    void checkIn(Flight flight, PassengerId traveler);                // backend finds the seat itself

    String describeFlight(Flight flight); // display text, so the menu never reads backend fields
    String describeSeat(Seat seat);
}