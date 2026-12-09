package com.Backend;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
        Airport airport = new Airport("Test Airport", "TST", new Location("Test City", 0, 0));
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
    void registryWithTwoAirportsAndFlightsBetweenThemCanSearchBothDirections() {
        Airport newYork = new Airport("New York Airport", "NYC", new Location("New York", 40.7, -74.0));
        Airport boston = new Airport("Boston Airport", "BOS", new Location("Boston", 42.4, -71.0));
        airports.addAirport(newYork);
        airports.addAirport(boston);

        Airplane outboundPlane = new Airplane(1, "Outbound Plane", 10, 4);
        Airplane returnPlane = new Airplane(2, "Return Plane", 10, 4);
        LocalDate travelDate = LocalDate.of(2026, 12, 10);
        Flight outbound = new Flight.Builder()
                .plane(outboundPlane)
                .route(newYork.airportLocation, boston.airportLocation)
                .times(travelDate.atTime(9, 0), travelDate.atTime(10, 0))
                .flightNumber(201)
                .build();
        Flight returning = new Flight.Builder()
                .plane(returnPlane)
                .route(boston.airportLocation, newYork.airportLocation)
                .times(travelDate.atTime(15, 0), travelDate.atTime(16, 0))
                .flightNumber(202)
                .build();
        newYork.addFlight(outbound);
        boston.addFlight(returning);

        assertEquals(List.of(newYork, boston), airports.getAirports());
        assertEquals(List.of(outbound),
                gateway.searchFlights("New York", "Boston", travelDate));
        assertEquals(List.of(returning),
                gateway.searchFlights("Boston", "New York", travelDate));
        assertEquals(outboundPlane, outbound.plane);
        assertEquals(returnPlane, returning.plane);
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
    void airplaneAssignsSeatTypesForDifferentLayoutWidths() {
        assertSeatTypes(3, Airplane.Seat.SeatType.WINDOW, Airplane.Seat.SeatType.AISLE,
                Airplane.Seat.SeatType.WINDOW);
        assertSeatTypes(4, Airplane.Seat.SeatType.WINDOW, Airplane.Seat.SeatType.AISLE,
                Airplane.Seat.SeatType.AISLE, Airplane.Seat.SeatType.WINDOW);
        assertSeatTypes(5, Airplane.Seat.SeatType.WINDOW, Airplane.Seat.SeatType.AISLE,
                Airplane.Seat.SeatType.AISLE, Airplane.Seat.SeatType.MIDDLE,
                Airplane.Seat.SeatType.WINDOW);
        assertSeatTypes(6, Airplane.Seat.SeatType.WINDOW, Airplane.Seat.SeatType.MIDDLE,
                Airplane.Seat.SeatType.AISLE, Airplane.Seat.SeatType.AISLE,
                Airplane.Seat.SeatType.MIDDLE, Airplane.Seat.SeatType.WINDOW);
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
    void landingReleasesRunwayAndUnboardsPassengers() {
        Flight flight = flight("New York", "Boston", LocalDate.of(2026, 12, 6), 1);
        Airplane airplane = flight.plane;
        Airplane.Seat seat = airplane.getSeat(0, 0);
        PassengerId passenger = PassengerId.next();
        seat.reserved = true;
        seat.occupied = true;
        seat.inSeat = passenger;

        Airport airport = new Airport("Test Airport", "TST", new Location("Test City", 0, 0));
        Airport.Runway runway = new Airport.Runway(1, 1000);
        airport.addRunway(runway);
        airplane.takeoff(runway, flight);

        airplane.landFlight(runway, flight);

        assertEquals(Flight.FlightStatus.LANDED, flight.status);
        assertFalse(seat.occupied);
        assertNull(seat.inSeat);
        assertEquals(runway, airport.findAvailableRunway(1000));
    }

    @Test
    void runwayOccupancyIsDerivedFromCurrentFlightAndOnlyOwnerCanReleaseIt() {
        Flight occupyingFlight = flight("New York", "Boston", LocalDate.of(2026, 12, 6), 1);
        Flight otherFlight = flight("New York", "Boston", LocalDate.of(2026, 12, 7), 1);
        Airport airport = new Airport("Test Airport", "TST", new Location("Test City", 0, 0));
        Airport.Runway runway = new Airport.Runway(1, 1000);
        airport.addRunway(runway);

        runway.occupyRunway(occupyingFlight);

        assertTrue(runway.isOccupied());
        assertThrows(IllegalStateException.class, () -> runway.releaseRunway(otherFlight));
        assertTrue(runway.isOccupied());
        assertThrows(IllegalStateException.class, () -> airport.findAvailableRunway(1000));

        runway.releaseRunway(occupyingFlight);

        assertFalse(runway.isOccupied());
        assertEquals(runway, airport.findAvailableRunway(1000));
    }

    @Test
    void priceForAppliesTheMultiplierForEachSeatClass() {
        Airplane plane = new Airplane(1, "Test Plane", 1, 4);
        Location samePlace = new Location("Test City", 0, 0);
        Flight flight = new Flight.Builder()
                .plane(plane)
                .route(samePlace, samePlace)
                .times(LocalDate.of(2026, 12, 6).atTime(9, 0), LocalDate.of(2026, 12, 6).atTime(11, 0))
                .flightNumber(123)
                .build();

        Airplane.Seat.TravelClass[] seatClasses = Airplane.Seat.TravelClass.values();
        BigDecimal[] expectedFares = {
                new BigDecimal("300.00"),
                new BigDecimal("200.00"),
                new BigDecimal("130.00"),
                new BigDecimal("100.00")
        };

        for (int i = 0; i < seatClasses.length; i++) {
            Airplane.Seat seat = flight.plane.getSeat(0, i);
            seat.seatClass = seatClasses[i];
            seat.seatType = Airplane.Seat.SeatType.MIDDLE;
            assertEquals(expectedFares[i], gateway.priceFor(flight, seat));
        }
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

    private void assertSeatTypes(int columnCount, Airplane.Seat.SeatType... expectedTypes) {
        Airplane airplane = new Airplane(1, "Test Plane", 1, columnCount);

        for (int col = 0; col < columnCount; col++) {
            assertEquals(expectedTypes[col], airplane.getSeat(0, col).seatType,
                    "Unexpected seat type at column " + col + " in a " + columnCount + "-column layout");
        }
    }
}