package com.Front.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.Backend.Airplane.Seat;
import com.Backend.Flight;
import com.Front.model.Passenger;
import com.Front.model.Ticket;

/**
 * Coordinates seat reservation, passenger balance charging, ticket issuance,
 * and ticket cancellation/refunds through an {@link AirportGateway}[cite: 22, 23].
 */
public class BookingService {
    private static final BigDecimal REFUND_RATE = BigDecimal.ONE; // 1.00 = full refund; change policy here

    private final AirportGateway gateway;

    public BookingService(AirportGateway gateway) { this.gateway = gateway; }

    /**
     * Reserves {@code seat}, charges {@code passenger} for the calculated fare,
     * and adds the issued {@link Ticket} to the passenger's account[cite: 14, 15, 22, 23].
     *
     * <p>If charging fails after the seat is reserved, the reservation is
     * released before rethrowing the exception[cite: 22, 23].
     *
     * @param passenger buyer whose balance and ticket list are updated[cite: 14, 23]
     * @param flight target flight for the booking[cite: 23]
     * @param seat seat to reserve[cite: 23]
     * @return the newly issued {@link Ticket}[cite: 15, 23]
     */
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

    /**
     * Releases the seat reservation, removes the ticket from {@code passenger},
     * and refunds the calculated refund amount to the passenger's balance[cite: 14, 15, 22, 23].
     *
     * @param passenger ticket holder requesting cancellation[cite: 14, 23]
     * @param ticket ticket to cancel[cite: 15, 23]
     * @return the refunded amount[cite: 23]
     * @throws ServiceExceptions.TicketNotFoundException if {@code passenger} does
     *         not hold {@code ticket}[cite: 14, 23, 27]
     */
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