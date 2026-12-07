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
                //TODO: Automatically adjust travel class and seat type
                seats[row][col] = new Seat(row, col, Seat.TravelClass.ECONOMY, Seat.SeatType.MIDDLE);
            }
        }
    }

    public void boardPassenger(PassengerId passenger) {
        //TODO: Get the passengers Seat from their Ticket and seat them there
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
