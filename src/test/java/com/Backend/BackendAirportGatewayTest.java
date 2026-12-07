package com.Backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BackendAirportGatewayTest {
    private AirportRegistry airports;
    private BackendAirportGateway gateway;

    @BeforeEach
    void setUp() {
        airports = new AirportRegistry();
        gateway = new BackendAirportGateway(airports, new PricingService());
    }

    @Test
    void searchFlightsReturnsMatchingRouteAndDateAndExcludesCancelledFlights() {
        Airport airport = new Airport("Test Airport", "TST");
        Flight matching = flight("New York", "Boston", LocalDate.of(2026, 12, 6), 2);
        Flight differentRoute = flight("New York", "Chicago", LocalDate.of(2026, 12, 6), 2);
        Flight differentDate = flight("New York", "Boston", LocalDate.of(2026, 12, 7), 2);
        Flight cancelled = flight("New York", "Boston", LocalDate.of(2026, 12, 6), 2);
        differentRoute.flightNumber = 124;
        differentDate.flightNumber = 125;
        cancelled.flightNumber = 126;
        cancelled.status = Flight.FlightStatus.CANCELLED;

        airport.addFlight(matching);
        airport.addFlight(differentRoute);
        airport.addFlight(differentDate);
        airport.addFlight(cancelled);
        airports.addAirport(airport);

        assertEquals(
                List.of(matching),
                gateway.searchFlights("New York", "Boston", LocalDate.of(2026, 12, 6))
        );
    }

    @Test
    void availableSeatsReturnsOnlyUnreservedAndUnoccupiedSeats() {
        Flight flight = flight("New York", "Boston", LocalDate.of(2026, 12, 6), 3);
        Airplane.Seat reservedSeat = flight.plane.getSeat(0, 0);
        Airplane.Seat occupiedSeat = flight.plane.getSeat(0, 1);
        Airplane.Seat availableSeat = flight.plane.getSeat(0, 2);
        reservedSeat.reserved = true;
        occupiedSeat.occupied = true;

        assertEquals(List.of(availableSeat), gateway.availableSeats(flight));
    }

    @Test
    void reserveAndReleaseSeatUpdateAvailability() {
        Flight flight = flight("New York", "Boston", LocalDate.of(2026, 12, 6), 1);
        Airplane.Seat seat = flight.plane.getSeat(0, 0);
        PassengerId traveler = PassengerId.next();

        gateway.reserveSeat(flight, seat, traveler);

        assertTrue(seat.reserved);
        assertEquals(traveler, seat.inSeat);
        assertTrue(gateway.availableSeats(flight).isEmpty());

        gateway.releaseSeat(flight, seat);

        assertFalse(seat.reserved);
        assertNull(seat.inSeat);
        assertEquals(List.of(seat), gateway.availableSeats(flight));
    }

    @Test
    void describeFlightIncludesFlightDetails() {
        Flight flight = flight("New York", "Boston", LocalDate.of(2026, 12, 6), 2);

        String description = gateway.describeFlight(flight);
        System.out.println(description);

    }

    @Test
    void describeSeatIncludesSeatDetails() {
        Flight flight = flight("New York", "Boston", LocalDate.of(2026, 12, 6), 1);
        Airplane.Seat seat = flight.plane.getSeat(0, 0);

        String description = gateway.describeSeat(seat);
        System.out.println(description);

    }

    @Test
    void availableSeatsRejectsNullFlight() {
        assertThrows(IllegalArgumentException.class, () -> gateway.availableSeats(null));
    }

    private Flight flight(String from, String to, LocalDate date, int seatCount) {
        Airplane plane = new Airplane(1, "Test Plane", 1, seatCount);
        return new Flight.Builder()
                .plane(plane)
                .route(new Location(from, 0, 0), new Location(to, 1, 1))
                .times(date.atTime(9, 0), date.atTime(11, 0))
                .flightNumber(123)
                .build();
    }
}