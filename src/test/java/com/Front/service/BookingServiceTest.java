package com.Front.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.Backend.Airplane.Seat;
import com.Backend.AirportRegistry;
import com.Backend.BackendAirportGateway;
import com.Backend.DemoData;
import com.Backend.Flight;
import com.Backend.PricingService;
import com.Front.model.ModelExceptions;
import com.Front.model.Passenger;
import com.Front.model.Ticket;

class BookingServiceTest {
    private AirportGateway gateway;
    private BookingService booking;
    private Flight flight;
    private Seat seat;

    @BeforeEach
    void setUp() {
        AirportRegistry registry = new AirportRegistry();
        DemoData.load(registry);
        gateway = new BackendAirportGateway(registry, new PricingService());
        booking = new BookingService(gateway);

        flight = gateway.searchFlights("Toronto", "Vancouver", LocalDate.of(2026, 12, 20))
                .getFirst();
        seat = gateway.availableSeats(flight).getFirst();
    }

    @Test
    void failedPaymentReleasesTheSeat() {
        Passenger broke = new Passenger("Broke");
        assertThrows(ModelExceptions.InsufficientFundsException.class,
                () -> booking.book(broke, flight, seat));
        assertTrue(gateway.availableSeats(flight).contains(seat));
        assertTrue(broke.getTickets().isEmpty());
    }

    @Test
    void successfulBookingChargesAndStoresTicket() {
        BigDecimal price = gateway.priceFor(flight, seat);
        Passenger p = new Passenger("Alex");
        p.deposit(price.add(new BigDecimal("50.00")));

        Ticket ticket = booking.book(p, flight, seat);

        assertEquals(new BigDecimal("50.00"), p.getBalance());
        assertTrue(!gateway.availableSeats(flight).contains(seat));
        assertTrue(p.getTickets().contains(ticket));
    }

    @Test
    void cancelRefundsReleasesAndRemoves() {
        BigDecimal price = gateway.priceFor(flight, seat);
        Passenger p = new Passenger("Alex");
        p.deposit(price);
        Ticket ticket = booking.book(p, flight, seat);

        BigDecimal refund = booking.cancel(p, ticket);

        assertEquals(price, refund);
        assertEquals(0, BigDecimal.ZERO.compareTo(p.getBalance()));
        assertTrue(gateway.availableSeats(flight).contains(seat));
        assertTrue(p.getTickets().isEmpty());
    }

    @Test
    void cancellingSomeoneElsesTicketIsRejected() {
        BigDecimal price = gateway.priceFor(flight, seat);
        Passenger owner = new Passenger("Owner");
        owner.deposit(price);
        Ticket ticket = booking.book(owner, flight, seat);

        assertThrows(ServiceExceptions.TicketNotFoundException.class,
                () -> booking.cancel(new Passenger("Thief"), ticket));
    }
}