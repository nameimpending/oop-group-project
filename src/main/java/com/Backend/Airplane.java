package com.Backend;
import java.util.List;

public class Airplane {
    private final int ID;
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
    public void takeoff(Airport.Runway departingRunway) {

        airborne = true;
    }
    public void landFlight(Airport.Runway arrivalRunway) {
        //TODO: Land the plane at a runway
        airborne = false;
        unboardPassengers();
    }

    public Seat getSeat(int row, int col) {
        return seats[row][col];
    }

}