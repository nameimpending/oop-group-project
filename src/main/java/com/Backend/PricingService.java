package com.Backend;

import java.math.BigDecimal;
import java.math.RoundingMode;


//* Handles all pricing calculations for tickets.
// BigDecimal is used for all prices to ensure full accuracy for costs.
// *//
public class PricingService {
    private static final BigDecimal BASE_FARE = new BigDecimal("100.00");
    private static final BigDecimal FARE_PER_KM = new BigDecimal("0.12");

    /**
     * Calculates a flight fare from the route distance, seat class, and seat type.
     * The result is rounded to two decimal places using {@link RoundingMode#HALF_UP}.
     *
     * @param flight flight whose route determines the distance component
     * @param seat seat whose class and type determine pricing adjustments
     * @return calculated fare
     * @throws IllegalArgumentException if the flight is {@code null}, or the seat or its class is {@code null}
     */
    public BigDecimal calculateFare(Flight flight, Airplane.Seat seat) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }
        if (seat == null || seat.seatClass == null) {
            throw new IllegalArgumentException("Seat and seat class are required");
        }

        double distanceKm = flight.departureLocation.coordinates
                .distanceTo(flight.arrivalLocation.coordinates);
        BigDecimal distanceFare = FARE_PER_KM.multiply(BigDecimal.valueOf(distanceKm));

        BigDecimal multiplier = switch (seat.seatClass) {
            case ECONOMY -> BigDecimal.ONE;
            case PREMIUM_ECO -> new BigDecimal("1.3");
            case BUSINESS -> new BigDecimal("2.0");
            case FIRST_CLASS -> new BigDecimal("3.0");
        };

        // Middle seats are cheaper
        BigDecimal seatModifier = (seat.seatType != Airplane.Seat.SeatType.MIDDLE) ? new BigDecimal(25) : new BigDecimal(0) ;

        return BASE_FARE.add(distanceFare).add(seatModifier)
                .multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
