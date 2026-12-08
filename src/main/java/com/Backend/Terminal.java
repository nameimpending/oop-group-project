package com.Backend;

import java.util.ArrayList;
import java.util.List;

public class Terminal {
    int terminalID;
    List<Gate> gates = new ArrayList<>();

    class Gate {
        List<PassengerId> waitingRoom = new ArrayList<>(); // Passengers in the waiting room
        Flight currentFlight;
        int gateNum;

        void checkIn(PassengerId passenger) {
            if (waitingRoom.contains(passenger)) {
                throw new IllegalArgumentException("Passenger with this ID already exists in the waiting room");
            }
            waitingRoom.add(passenger);
        }
        void startBoarding() {
            for (PassengerId passenger : waitingRoom) {
                try {
                    currentFlight.plane.boardPassenger(passenger);
                } catch (IllegalStateException | IllegalArgumentException e) {
                    System.out.println("Could not board passenger " + passenger + ": " + e.getMessage());
                }
            }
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
