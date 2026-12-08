package com.Backend;

import java.time.LocalDateTime;
import java.util.Objects;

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



    enum FlightStatus {
        SCHEDULED, DELAYED, BOARDING, DEPARTED, CANCELLED, LANDED
    }
    FlightStatus status;

    public void setPlane(Airplane plane) {
        this.plane = plane;
    }

    public void setArrivalLocation(Location arrivalLocation) {
        this.arrivalLocation = arrivalLocation;
    }

    public void setDepartureLocation(Location departureLocation) {
        this.departureLocation = departureLocation;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public void setArrivalTerminal(Terminal arrivalTerminal) {
        this.arrivalTerminal = arrivalTerminal;
    }

    public void setDepartureTerminal(Terminal departureTerminal) {
        this.departureTerminal = departureTerminal;
    }

    public void setFlightNumber(int flightNumber) {
        this.flightNumber = flightNumber;
    }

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


        public Builder plane(Airplane plane) {
            this.plane = plane;
            return this;
        }

        public Builder route(Location departure, Location arrival) {
            this.departureLocation = departure;
            this.arrivalLocation = arrival;
            return this;
        }

        public Builder times(LocalDateTime departure, LocalDateTime arrival) {
            this.departureTime = departure;
            this.arrivalTime = arrival;
            return this;
        }

        public Builder terminals(Terminal departure, Terminal arrival) {
            this.departureTerminal = departure;
            this.arrivalTerminal = arrival;
            return this;
        }

        public Builder departureGateNumber(Integer gateNumber) {
            this.departureGateNumber = gateNumber;
            return this;
        }

        public Builder flightNumber(int flightNumber) {
            this.flightNumber = flightNumber;
            return this;
        }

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


    void setStatus(FlightStatus newStatus) {
        status = newStatus;
    }

    void cancelFlight() {
        //TODO: Implement this
    }

}
