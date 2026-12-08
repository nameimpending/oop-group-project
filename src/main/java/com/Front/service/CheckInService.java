package com.Front.service;

import com.Front.model.Passenger;
import com.Front.model.Ticket;

/**
 * Verifies ticket ownership before delegating gate check-in to {@link AirportGateway}[cite: 14, 15, 22, 24].
 */
public class CheckInService {
    private final AirportGateway gateway;

    public CheckInService(AirportGateway gateway) { this.gateway = gateway; }

    /**
     * Checks {@code passenger} in for {@code ticket.flight()} if the passenger
     * owns the ticket[cite: 14, 15, 24].
     *
     * @param passenger passenger checking in[cite: 14, 24]
     * @param ticket ticket proving ownership and flight assignment[cite: 15, 24]
     * @throws ServiceExceptions.TicketNotFoundException if {@code ticket} does not
     *         belong to {@code passenger}[cite: 14, 24, 27]
     */
    public void checkIn(Passenger passenger, Ticket ticket) {
        if (!passenger.getTickets().contains(ticket)) {
            throw new ServiceExceptions.TicketNotFoundException(ticket.confirmationCode());
        }
        gateway.checkIn(ticket.flight(), passenger.getPassengerId()); // his side looks up the seat
    }
}