package com.Front.service;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.Backend.Airplane.Seat;
import com.Backend.Flight;
import com.Backend.PassengerId;
import com.Front.model.ModelExceptions;
import com.Front.model.Passenger;
import com.Front.model.Ticket;

class BookingServiceTest {
    private int seatsReleased = 0; // counts how often the booking logic gave a seat back

    private final BookingService booking = new BookingService(new NoBackendGateway() {
        @Override public BigDecimal priceFor(Flight f, Seat s)       { return new BigDecimal("100.00"); }
        @Override public void reserveSeat(Flight f, Seat s, PassengerId id) { /* always succeeds */ }
        @Override public void releaseSeat(Flight f, Seat s)          { seatsReleased++; }
    });

    @Test
    void failedPaymentReleasesTheSeat() {
        Passenger broke = new Passenger("Broke");                       // balance 0
        assertThrows(ModelExceptions.InsufficientFundsException.class,
                () -> booking.book(broke, null, null));
        assertEquals(1, seatsReleased);                                 // no ghost reservation
        assertTrue(broke.getTickets().isEmpty());
    }

    @Test
    void successfulBookingChargesAndStoresTicket() {
        Passenger p = new Passenger("Alex");
        p.deposit(new BigDecimal("150.00"));
        Ticket ticket = booking.book(p, null, null);
        assertEquals(new BigDecimal("50.00"), p.getBalance());
        assertTrue(p.getTickets().contains(ticket));
        assertEquals(0, seatsReleased);
    }

    @Test
    void cancelRefundsReleasesAndRemoves() {
        Passenger p = new Passenger("Alex");
        p.deposit(new BigDecimal("100.00"));
        Ticket ticket = booking.book(p, null, null);                    // balance now 0
        assertEquals(new BigDecimal("100.00"), booking.cancel(p, ticket));
        assertEquals(new BigDecimal("100.00"), p.getBalance());
        assertEquals(1, seatsReleased);
        assertTrue(p.getTickets().isEmpty());
    }

    @Test
    void cancellingSomeoneElsesTicketIsRejected() {
        Passenger owner = new Passenger("Owner");
        owner.deposit(new BigDecimal("100.00"));
        Ticket ticket = booking.book(owner, null, null);
        assertThrows(ServiceExceptions.TicketNotFoundException.class,
                () -> booking.cancel(new Passenger("Thief"), ticket));
    }
}