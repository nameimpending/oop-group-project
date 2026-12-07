package com.Backend;

import java.math.BigDecimal;
import java.math.RoundingMode;

//* Handles all pricing calculations for tickets.
// BigDecimal is used for all prices to ensure full accuracy for costs.
// *//
public class PricingService {
    private static final BigDecimal BASE_FARE = new BigDecimal("100.00");
    //TODO: Add more factors to the calculation of seat pricing
    public BigDecimal calculateFare(Flight flight, Airplane.Seat seat) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }
        if (seat == null || seat.seatClass == null) {
            throw new IllegalArgumentException("Seat and seat class are required");
        }

        BigDecimal multiplier = switch (seat.seatClass) {
            case ECONOMY -> BigDecimal.ONE;
            case PREMIUM_ECO -> new BigDecimal("1.3");
            case BUSINESS -> new BigDecimal("2.0");
            case FIRST_CLASS -> new BigDecimal("3.0");
        };

        // Middle seats are cheaper
        BigDecimal seatModifier = (seat.seatType != Airplane.Seat.SeatType.MIDDLE) ? new BigDecimal(25) : new BigDecimal(0) ;

        BigDecimal calculation = BASE_FARE;
        calculation = calculation.add(seatModifier);
        calculation = calculation.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);


        return calculation;
    }
}
