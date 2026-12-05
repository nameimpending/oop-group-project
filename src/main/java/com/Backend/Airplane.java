package com.Backend;
import java.util.List;
import com.Front.model.Passenger;
public class Airplane {
    private final int ID;
    String planeName;
    List<Passenger> passengers;
    Seat[][] seats;
    int rows = 20;
    int cols = 4;

    public class Seat {
        public enum TravelClass {
            FIRST_CLASS, BUSINESS, PREMIUM_ECO, ECONOMY
        }
        int rowNumber;
        int colNumber;
        TravelClass seatClass;
        boolean occupied = false;
        Passenger inSeat;

        Seat(int row, int col, TravelClass newClass) {
            rowNumber = row;
            colNumber = col;
            seatClass = newClass;
            occupied = false;
        }

        String getString() {
            //TODO: Convert row and col to str
            return "1A";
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
                //TODO: Automatically adjust travel class
                seats[row][col] = new Seat(row, col, Seat.TravelClass.ECONOMY);
            }
        }
    }

    public void boardPassenger(Passenger passenger) {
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
    public void takeoff() {
        airborne = true;
    }
    public void landFlight() {
        airborne = false;
        unboardPassengers();
    }

    public Seat getSeat(int row, int col) {
        return seats[row][col];
    }

}
