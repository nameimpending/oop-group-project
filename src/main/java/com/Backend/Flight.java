package com.Backend;

import java.time.LocalDateTime;

public class Flight {
    Airplane plane;
    Location arrivalLocation;
    Location departureLocation;
    LocalDateTime departureTime;
    LocalDateTime arrivalTime;
    Terminal departureTerminal;
    Terminal arrivalTerminal;
    int flightNumber;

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

    interface Builder {
        void buildPlane();
        void buildArrivalLocation();
        void buildDepartureLocation();
        void buildDepartureTime();
        void buildArrivalTime();
        void buildArrivalTerminal();
        void buildDepartureTerminal();
        void buildFlightNumber();
        Flight getResult();
    }

    class FlightBuilder implements Builder {
        Airplane plane;
        Location arrivalLocation;
        Location departureLocation;
        LocalDateTime departureTime;
        LocalDateTime arrivalTime;
        Terminal departureTerminal;
        Terminal arrivalTerminal;
        int flightNumber;

        private Flight flight = new Flight();

        @Override
        public void buildPlane() {
            flight.setPlane(plane);
        }

        @Override
        public void buildArrivalLocation() {
            flight.setArrivalLocation(arrivalLocation);
        }

        @Override
        public void buildDepartureLocation() {
            flight.setDepartureLocation(departureLocation);
        }

        @Override
        public void buildDepartureTime() {
            flight.setDepartureTime(departureTime);
        }

        @Override
        public void buildArrivalTime() {
            flight.setArrivalTime(arrivalTime);
        }

        @Override
        public void buildArrivalTerminal() {
            flight.setArrivalTerminal(arrivalTerminal);
        }

        @Override
        public void buildDepartureTerminal() {
            flight.setDepartureTerminal(departureTerminal);
        }

        @Override
        public void buildFlightNumber() {
            flight.setFlightNumber(flightNumber); //TODO: Set this dynamically
        }

        @Override
        public Flight getResult() {
            return flight;
        }
    }
    class FlightDirector {
        public void construct(Builder builder) {
            builder.buildPlane();
            builder.buildArrivalLocation();
            builder.buildArrivalTerminal();
            builder.buildArrivalTime();
            builder.buildDepartureLocation();
            builder.buildDepartureTerminal();
            builder.buildDepartureTime();
            builder.buildFlightNumber();

        }

    }

}
