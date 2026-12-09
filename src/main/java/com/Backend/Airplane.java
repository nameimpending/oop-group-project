package com.Backend;
import java.util.List;

/** The Airplane class is used with the Flight class to transport passengers. */
public class Airplane {
    final int ID;
    String planeName;
    List<PassengerId> passengers;
    Seat[][] seats;
    int rows = 20;
    int cols = 4;

    /** The Seat class represents a seat on an Airplane, with a unique row and column.
     * Every airplane has a multidimensional array of Seats
     * Passengers can buy tickets in the front end to reserve a seat on a plane
     * Seats contain info on travel class and position that affect ticket price calculation */
    public class Seat {
        /** The travel class of a Seat, automatically adjusted when setting up a plane.
         * Seats closer to the front are of a higher class and more expensive in the PricingService. */
        public enum TravelClass {
            FIRST_CLASS, BUSINESS, PREMIUM_ECO, ECONOMY
        }
        /** The type of seat this seat is, being Aisle, Middle, or Window.
         * It is automatically assigned based on its position in the plane and how many columns there are.*/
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


        /**
         * Creates a seat at the specified zero-based position.
         *
         * @param row zero-based row index
         * @param col zero-based column index
         * @param newClass travel class assigned to the seat
         * @param newType seat type assigned to the seat
         */
        Seat(int row, int col, TravelClass newClass, SeatType newType) {
            rowNumber = row;
            colNumber = col;
            seatClass = newClass;
            seatType = newType;
            occupied = false;
        }

        /* This function can be edited to change what rows count as which class*/
        /**
         * Returns the travel class assigned to a row.
         *
         * @param row zero-based row index
         * @return the class for the row
         */
        private static Seat.TravelClass classForRow(int row) {
            if (row < 2) return Seat.TravelClass.FIRST_CLASS;
            if (row < 5) return Seat.TravelClass.BUSINESS;
            if (row < 10) return Seat.TravelClass.PREMIUM_ECO;
            return Seat.TravelClass.ECONOMY;
        }
        /**
         * Assigns a seat type based on its zero-based column and the row width.
         *
         * @param col zero-based column index
         * @param colSize number of columns in the row
         * @return the seat type for the column
         * @throws IllegalArgumentException if {@code col} is outside the row
         */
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

        /**
         * Returns the seat label, using one-based rows and spreadsheet-style columns.
         *
         * @return the seat label
         */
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

    /**
     * Creates an airplane and initializes its seat layout.
     *
     * @param newID airplane identifier
     * @param newName airplane name
     * @param rowSize number of seat rows
     * @param colSize number of seats per row
     * @throws NegativeArraySizeException if either dimension is negative
     */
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

    /**
     * Returns this airplane's identifier.
     *
     * @return airplane identifier
     */
    public int getId() {
        return ID;
    }

    /**
     * Marks the passenger's reserved seat as occupied.
     *
     * @param passenger passenger identifier to board
     * @throws IllegalArgumentException if {@code passenger} is {@code null}
     * @throws IllegalStateException if the passenger has no reserved seat or is already boarded
     */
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

    /**
     * Clears occupied-seat state and passenger assignments without removing reservations.
     */
    public void unboardPassengers() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                seats[row][col].occupied = false;
                seats[row][col].inSeat = null;
            }
        }
    }
    /**
     * Occupies the runway, marks the airplane airborne, and marks the flight departed.
     * The runway is released regardless of if the status update completes.
     *
     * @param departingRunway runway used for takeoff
     * @param flight flight using this airplane
     * @throws IllegalArgumentException if {@code flight} is {@code null} or uses another airplane
     * @throws IllegalStateException if this airplane is already airborne or the runway is occupied
     */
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
    /**
     * Occupies the arrival runway, unboards passengers, and marks the flight as landed.
     * The runway is released when landing processing completes.
     *
     * @param arrivalRunway runway used for landing
     * @param flight flight using this airplane
     * @throws IllegalArgumentException if the runway is {@code null}, or the flight is {@code null}
     *                                   or uses another airplane
     * @throws IllegalStateException if this airplane is already landed or the runway is occupied
     */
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

    /**
     * Returns the seat at the specified zero-based row and column.
     *
     * @param row zero-based row index
     * @param col zero-based column index
     * @return the seat at the requested position
     * @throws IndexOutOfBoundsException if either index is outside the seat layout
     */
    public Seat getSeat(int row, int col) {
        return seats[row][col];
    }

}