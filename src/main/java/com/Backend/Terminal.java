package com.Backend;

import java.util.ArrayList;
import java.util.List;

public class Terminal {
    int terminalID;
    List<Gate> gates = new ArrayList<>();

    class Gate {
        List<PassengerId> waitingRoom; // Passengers in the waiting room
        Flight currentFlight;
        int gateNum;

        void checkIn(PassengerId passenger) {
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
