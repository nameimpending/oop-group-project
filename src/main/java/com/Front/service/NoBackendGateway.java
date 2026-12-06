package com.Front.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.Backend.Airplane.Seat;
import com.Backend.Flight;
import com.Backend.PassengerId;

/**
 * Placeholder until the backend adapter exists: searches find nothing and everything
 * else fails loudly. Not final, so tests can override just the methods they need.
 */
public class NoBackendGateway implements AirportGateway {
    private static UnsupportedOperationException notConnected() {
        return new UnsupportedOperationException("Backend not connected yet");
    }

    @Override public List<Flight> searchFlights(String from, String to, LocalDate day) { return List.of(); }
    @Override public List<Seat> availableSeats(Flight flight)              { throw notConnected(); }
    @Override public BigDecimal priceFor(Flight flight, Seat seat)         { throw notConnected(); }
    @Override public void reserveSeat(Flight f, Seat s, PassengerId id)    { throw notConnected(); }
    @Override public void releaseSeat(Flight flight, Seat seat)            { throw notConnected(); }
    @Override public void checkIn(Flight flight, PassengerId traveler)     { throw notConnected(); }
    @Override public String describeFlight(Flight flight)                  { throw notConnected(); }
    @Override public String describeSeat(Seat seat)                        { throw notConnected(); }
}