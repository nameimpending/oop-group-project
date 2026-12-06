package com.Front.service;

import com.Backend.Flight;
import com.Backend.Airplane.Seat;
import com.Front.model.Passenger;
import com.Front.model.Ticket;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Turns "I want seat 12A" into a paid ticket, and back again on cancellation. */
public class BookingService {
    private static final BigDecimal REFUND_RATE = BigDecimal.ONE; // 1.00 = full refund; change policy here

    private final AirportGateway gateway;

    public BookingService(AirportGateway gateway) { this.gateway = gateway; }

    /** Reserve, then charge, then issue. A failure after the reservation releases the seat. */
    public Ticket book(Passenger passenger, Flight flight, Seat seat) {
        BigDecimal price = gateway.priceFor(flight, seat);

        gateway.reserveSeat(flight, seat, passenger.getPassengerId());
        try {
            passenger.charge(price);
        } catch (RuntimeException e) {
            gateway.releaseSeat(flight, seat); // undo the reservation, then report the error
            throw e;
        }

        Ticket ticket = Ticket.issue(flight, seat, price, passenger);
        passenger.addTicket(ticket);
        return ticket;
    }

    /** Frees the seat, removes the ticket and refunds per REFUND_RATE. Returns the refund amount. */
    public BigDecimal cancel(Passenger passenger, Ticket ticket) {
        if (!passenger.getTickets().contains(ticket)) {
            throw new ServiceExceptions.TicketNotFoundException(ticket.confirmationCode());
        }
        // The only step that can fail goes first, so a failure leaves everything unchanged
        gateway.releaseSeat(ticket.flight(), ticket.seat());
        passenger.removeTicket(ticket);

        BigDecimal refund = ticket.pricePaid().multiply(REFUND_RATE).setScale(2, RoundingMode.HALF_UP);
        if (refund.signum() > 0) passenger.deposit(refund); // deposit() rejects zero
        return refund;
    }
}