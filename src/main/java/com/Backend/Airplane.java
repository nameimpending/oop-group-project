package com.Backend;
import java.util.List;

public class Airplane {
    final int ID;
    String planeName;
    List<PassengerId> passengers;
    Seat[][] seats;
    int rows = 20;
    int cols = 4;

    public class Seat {
        public enum TravelClass {
            FIRST_CLASS, BUSINESS, PREMIUM_ECO, ECONOMY
        }
        public enum SeatType {
            AISLE, MIDDLE, WINDOW
        }
        int rowNumber;
        int colNumber;
        TravelClass seatClass;
        SeatType seatType;

        boolean reserved = false;
        boolean occupied = false;
        PassengerId inSeat;


        Seat(int row, int col, TravelClass newClass, SeatType newType) {
            rowNumber = row;
            colNumber = col;
            seatClass = newClass;
            seatType = newType;
            occupied = false;
        }

        /* This function can be edited to change what rows count as which class*/
        //TODO: Make this configurable
        private static Seat.TravelClass classForRow(int row) {
            if (row < 2) return Seat.TravelClass.FIRST_CLASS;
            if (row < 5) return Seat.TravelClass.BUSINESS;
            if (row < 10) return Seat.TravelClass.PREMIUM_ECO;
            return Seat.TravelClass.ECONOMY;
        }
        private static Seat.SeatType assignSeatType(int col, int colSize) {
            if (col < 0 || col >= colSize) {
                throw new IllegalArgumentException("Column must be within the seat layout");
            }

            if (col == 0 || col == colSize - 1) {
                return SeatType.WINDOW;
            }

            if (colSize <= 4) {
                return SeatType.AISLE;
            }

            int firstAisleSeat = colSize / 2 - 1;
            if (col == firstAisleSeat || col == firstAisleSeat + 1) {
                return SeatType.AISLE;
            }

            return SeatType.MIDDLE;
        }

        String getString() {
            StringBuilder columnLabel = new StringBuilder();
            int column = colNumber + 1;
            while (column > 0) {
                column--;
                columnLabel.append((char) ('A' + column % 26));
                column /= 26;
            }

            return (rowNumber + 1) + columnLabel.reverse().toString();
        }

    }

    private boolean airborne = false;

    Airplane(int newID, String newName, int rowSize, int colSize) {
        // Flights and Passengers are always empty at first

        ID = newID;
        planeName = newName;
        rows = rowSize;
        cols = colSize;
        seats = new Seat[rows][cols];
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Seat.TravelClass travelClass = Seat.classForRow(row);
                Seat.SeatType seatType = Seat.assignSeatType(col, cols);
                seats[row][col] = new Seat(row, col, travelClass, seatType);
            }
        }
    }

    public int getId() {
        return ID;
    }

    public void boardPassenger(PassengerId passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger ID cannot be null");
        }

        for (Seat[] row : seats) {
            for (Seat seat : row) {
                if (seat.reserved && passenger.equals(seat.inSeat)) {
                    if (seat.occupied) {
                        throw new IllegalStateException("Passenger is already boarded");
                    }
                    seat.occupied = true;
                    return;
                }
            }
        }

        throw new IllegalStateException("Passenger has no reserved seat on this airplane");
    }

    public void unboardPassengers() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                seats[row][col].occupied = false;
                seats[row][col].inSeat = null;
            }
        }
    }
    public void takeoff(Airport.Runway departingRunway, Flight flight) {
        if (airborne) throw new IllegalStateException("Airplane is already airborne");
        if (flight == null || flight.plane != this) {
            throw new IllegalArgumentException("Flight must use this airplane");
        }

        departingRunway.occupyRunway(flight);
        try {
            airborne = true;
            flight.setStatus(Flight.FlightStatus.DEPARTED);
        } finally {
            // Releases the runway regardless of what happens in case something goes wrong during the takeoff process
            departingRunway.releaseRunway(flight);
        }

        airborne = true;
    }
    public void landFlight(Airport.Runway arrivalRunway, Flight flight) {
        if (!airborne) throw new IllegalStateException("Airplane is currently landed");
        if (arrivalRunway == null) {
            throw new IllegalArgumentException("Arrival runway cannot be null");
        }
        if (flight == null || flight.plane != this) {
            throw new IllegalArgumentException("Flight must use this airplane");
        }

        arrivalRunway.occupyRunway(flight);
        try {
            unboardPassengers();
            airborne = false;
            flight.setStatus(Flight.FlightStatus.LANDED);
        } finally {
            arrivalRunway.releaseRunway(flight);
        }
    }

    public Seat getSeat(int row, int col) {
        return seats[row][col];
    }

}