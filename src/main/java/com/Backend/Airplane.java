package com.Backend;
import java.util.List;
import com.Front.model.Passenger;
public class Airplane {
    private int ID;
    String planeName;
    List<Flight> flights;
    List<Passenger> passengers;
    List<Seat> seats;

    public class Seat {
        public enum TravelClass {
            FIRST_CLASS, BUSINESS, PREMIUM_ECO, ECONOMY
        }
        int rowNumber;
        int colNumber;
        TravelClass seatClass;
        boolean occupied = false;

    }

    private boolean airborne = false;

    Airplane(int newID, String newName) {
        // Flights and Passengers are always empty at first
        ID = newID;
        planeName = newName;
        //TODO: Initialize list of seats
    }

    public void addFlight(Flight newFlight) {

    }
    public void boardPassenger(Passenger passenger) {

    }
    public void unboardPassengers() {
        // Unboard all passengers from a flight
    }
    public void takeoff() {
        airborne = true;
    }
    public void landFlight() {
        airborne = false;
    }


}
