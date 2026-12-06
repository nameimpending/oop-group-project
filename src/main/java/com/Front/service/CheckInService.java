package com.Front.service;

import com.Front.model.Passenger;
import com.Front.model.Ticket;

/** Where the two halves meet: your ticket proves who they are, his gate does the rest. */
public class CheckInService {
    private final AirportGateway gateway;

    public CheckInService(AirportGateway gateway) { this.gateway = gateway; }

    public void checkIn(Passenger passenger, Ticket ticket) {
        if (!passenger.getTickets().contains(ticket)) {
            throw new ServiceExceptions.TicketNotFoundException(ticket.confirmationCode());
        }
        gateway.checkIn(ticket.flight(), passenger.getPassengerId()); // his side looks up the seat
    }
}