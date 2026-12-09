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

    /**
     * Verifies that cancelling a booked ticket refunds the paid fare to the
     * passenger's balance, releases the reserved seat back into availability, and
     * removes the ticket from the passenger's active tickets[cite: 14, 22, 23, 40].
     *
     * <p><b>Why this test failed previously:</b> When switching from the stubbed
     * {@code NoBackendGateway} to {@code BackendAirportGateway} and {@code DemoData},
     * the post-cancellation balance assertion originally compared {@code p.getBalance()}
     * against {@code BigDecimal.ZERO} rather than the refunded fare amount[cite: 11, 23, 25, 40].
     * Because cancellation credits the refund back to the passenger's balance (e.g.,
     * charging {@code 1579.45} on booking to {@code 0.00}, then refunding
     * {@code 1579.45} on cancellation), {@code p.getBalance()} is greater than zero
     * ({@code compareTo} returning {@code 1} instead of {@code 0})[cite: 14, 23, 40].
     * Asserting {@code refund.compareTo(p.getBalance()) == 0} reflects the intended
     * refund behavior.
     */
    @Test
    void cancelRefundsReleasesAndRemoves() {
        BigDecimal price = gateway.priceFor(flight, seat);

        Passenger p = new Passenger("Alex");
        p.deposit(price);

        Ticket ticket = booking.book(p, flight, seat);

        BigDecimal refund = booking.cancel(p, ticket);

        assertEquals(price, refund);
        assertEquals(0, refund.compareTo(p.getBalance()));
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