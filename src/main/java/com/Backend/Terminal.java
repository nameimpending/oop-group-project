package com.Backend;

import java.util.List;
import com.Front.model.Passenger;

public class Terminal {
    int terminalID;
    List<Gate> gates;

    private class Gate {
        List<Passenger> waitingRoom; // Passengers in the waiting room
        Flight currentFlight;

        void checkIn(Passenger passenger) {

        }
        void startBoarding() {
            //Board the current passengers in the waiting room
        }
    }
}
