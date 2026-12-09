package com.Backend;

import java.time.LocalDateTime;
import java.util.Objects;

/** The flight class is used to schedule flights and is the main functionality of the program.
 * A list of flights is stored inside individual Airports.
 * Flight info contains info about the departure and arrival locations and times.
 * A flight is constructed using the Builder pattern.*/
public class Flight {
    Airplane plane;
    Location arrivalLocation;
    Location departureLocation;
    LocalDateTime departureTime;
    LocalDateTime arrivalTime;
    Terminal departureTerminal;
    Integer departureGateNumber;
    Terminal arrivalTerminal;
    int flightNumber;

    /** The status of a flight.
     * Scheduled = Flight is on schedule but hasn't departed yet.
     * Delayed = Flight has been delayed.
     * Boarding = Flight is in the process of boarding
     * Departed = Flight has departed
     * Cancelled = The flight was canceled.
     * Landed = Flight landed successfully and the flight ended.*/
    enum FlightStatus {
        SCHEDULED, DELAYED, BOARDING, DEPARTED, CANCELLED, LANDED
    }
    FlightStatus status;

    /**
     * Sets the airplane assigned to this flight.
     *
     * @param plane assigned airplane
     */
    public void setPlane(Airplane plane) {
        this.plane = plane;
    }

    /**
     * Sets this flight's arrival location.
     *
     * @param arrivalLocation arrival location
     */
    public void setArrivalLocation(Location arrivalLocation) {
        this.arrivalLocation = arrivalLocation;
    }

    /**
     * Sets this flight's departure location.
     *
     * @param departureLocation departure location
     */
    public void setDepartureLocation(Location departureLocation) {
        this.departureLocation = departureLocation;
    }

    /**
     * Sets this flight's departure time.
     *
     * @param departureTime departure date and time
     */
    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    /**
     * Sets this flight's arrival time.
     *
     * @param arrivalTime arrival date and time
     */
    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    /**
     * Sets the arrival terminal.
     *
     * @param arrivalTerminal arrival terminal, or {@code null} if unassigned
     */
    public void setArrivalTerminal(Terminal arrivalTerminal) {
        this.arrivalTerminal = arrivalTerminal;
    }

    /**
     * Sets the departure terminal.
     *
     * @param departureTerminal departure terminal, or {@code null} if unassigned
     */
    public void setDepartureTerminal(Terminal departureTerminal) {
        this.departureTerminal = departureTerminal;
    }

    /**
     * Sets this flight's number.
     *
     * @param flightNumber flight number
     */
    public void setFlightNumber(int flightNumber) {
        this.flightNumber = flightNumber;
    }

    /**
     * Builds a flight by collecting its required route, schedule, and airplane values.
     */
    public static class Builder {
        private Airplane plane;
        private Location departureLocation;
        private Location arrivalLocation;
        private LocalDateTime departureTime;
        private LocalDateTime arrivalTime;
        private Terminal departureTerminal;
        private Integer departureGateNumber;
        private Terminal arrivalTerminal;
        private int flightNumber;

        /**
         * Assigns the airplane for the flight being built.
         *
         * @param plane airplane to assign
         * @return this builder
         */
        public Builder plane(Airplane plane) {
            this.plane = plane;
            return this;
        }

        /**
         * Assigns the departure and arrival locations.
         *
         * @param departure departure location
         * @param arrival arrival location
         * @return this builder
         */
        public Builder route(Location departure, Location arrival) {
            this.departureLocation = departure;
            this.arrivalLocation = arrival;
            return this;
        }

        /**
         * Assigns the departure and arrival times.
         *
         * @param departure departure date and time
         * @param arrival arrival date and time
         * @return this builder
         */
        public Builder times(LocalDateTime departure, LocalDateTime arrival) {
            this.departureTime = departure;
            this.arrivalTime = arrival;
            return this;
        }

        /**
         * Assigns the departure and arrival terminals.
         *
         * @param departure departure terminal, or {@code null} if unassigned
         * @param arrival arrival terminal, or {@code null} if unassigned
         * @return this builder
         */
        public Builder terminals(Terminal departure, Terminal arrival) {
            this.departureTerminal = departure;
            this.arrivalTerminal = arrival;
            return this;
        }

        /**
         * Assigns the departure gate number.
         *
         * @param gateNumber departure gate number, or {@code null} if unassigned
         * @return this builder
         */
        public Builder departureGateNumber(Integer gateNumber) {
            this.departureGateNumber = gateNumber;
            return this;
        }

        /**
         * Assigns the flight number.
         *
         * @param flightNumber flight number
         * @return this builder
         */
        public Builder flightNumber(int flightNumber) {
            this.flightNumber = flightNumber;
            return this;
        }

        /**
         * Creates the flight with the configured values and initial {@code SCHEDULED} status.
         *
         * @return the configured flight
         * @throws NullPointerException if the airplane, route endpoint, or time is missing
         * @throws IllegalArgumentException if arrival is not after departure
         */
        public Flight build() {
            Objects.requireNonNull(plane, "plane");
            Objects.requireNonNull(departureLocation, "departureLocation");
            Objects.requireNonNull(arrivalLocation, "arrivalLocation");
            Objects.requireNonNull(departureTime, "departureTime");
            Objects.requireNonNull(arrivalTime, "arrivalTime");

            if (!arrivalTime.isAfter(departureTime)) {
                throw new IllegalArgumentException("Arrival must be after departure");
            }

            Flight flight = new Flight();
            flight.plane = plane;
            flight.departureLocation = departureLocation;
            flight.arrivalLocation = arrivalLocation;
            flight.departureTime = departureTime;
            flight.arrivalTime = arrivalTime;
            flight.departureTerminal = departureTerminal;
            flight.departureGateNumber = departureGateNumber;
            flight.arrivalTerminal = arrivalTerminal;
            flight.flightNumber = flightNumber;
            flight.status = FlightStatus.SCHEDULED;
            return flight;
        }
    }

    /**
     * Updates this flight's status.
     *
     * @param newStatus status to assign
     */
    void setStatus(FlightStatus newStatus) {
        status = newStatus;
    }

    /**
     * Cancels this flight and releases its departure gate and waiting passengers.
     * Airplane seat reservations are not modified.
     *
     * @throws IllegalStateException if the flight has departed or landed
     */
    void cancelFlight() {
        if (status == FlightStatus.DEPARTED || status == FlightStatus.LANDED) {
            throw new IllegalStateException("A departed or landed flight cannot be cancelled");
        }

        status = FlightStatus.CANCELLED;
        if (departureTerminal == null) {
            return;
        }

        for (Terminal.Gate gate : departureTerminal.gates) {
            if (gate.currentFlight == this) {
                gate.currentFlight = null;
                gate.waitingRoom.clear();
            }
        }
    }

}
