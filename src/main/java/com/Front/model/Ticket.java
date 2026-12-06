package com.Front.model;

import com.Backend.Airplane;
import com.Backend.Flight;
import java.math.BigDecimal;
import java.util.UUID;

import com.Backend.Airplane.Seat;
import com.Backend.Flight;

/**
 * Proof of a completed purchase. Stores the owner's ID rather than the Passenger
 * object, which avoids a Passenger <-> Ticket reference loop (toString/equals recursion).
 */
public record Ticket(String confirmationCode, Flight flight, Airplane.Seat seat,
                     BigDecimal pricePaid, int ownerId) {

    /** Factory so every ticket gets a unique confirmation code. */
    public static Ticket issue(Flight flight, Airplane.Seat seat, BigDecimal price, Passenger owner) {
        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Ticket(code, flight, seat, price, owner.getCustomerId());
    }
}