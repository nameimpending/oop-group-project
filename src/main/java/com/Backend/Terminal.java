package com.Backend;

import java.util.List;
import com.Front.model.Passenger;

public class Terminal {
    int terminalID;
    List<Gate> gates;

    private class Gate {
        List<Passenger> waitingRoom; // Passengers in the waiting room
        Flight currentFlight;
        int gateNum;

        void checkIn(Passenger passenger) {
            waitingRoom.add(passenger);
        }
        void startBoarding() {
            //Board the current passengers in the waiting room
            //Board in order of seats not in order of the waitingRoom list
        }
        public Gate(int num) {
            gateNum = num;
        }
    }

    Terminal (int id, int gateCount) {
        terminalID = id;
        for (int i = 0; i < gateCount; i++) {
            gates.add(new Gate(i + 1));
        }
    }
}
