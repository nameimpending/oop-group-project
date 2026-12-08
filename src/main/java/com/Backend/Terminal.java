package com.Backend;

import java.util.ArrayList;
import java.util.List;

/** The terminal is a class used in Airports to board passengers onto the right flight.
 * Each flight departs from a certain terminal. */
public class Terminal {
    int terminalID;
    List<Gate> gates = new ArrayList<>();

    /** The gate is used for boarding. Passengers must check in and enter the gate before boarding their flight. */
    static class Gate {
        List<PassengerId> waitingRoom = new ArrayList<>(); // Passengers in the waiting room
        Flight currentFlight;
        int gateNum;

        /**
         * Adds a passenger to this gate's waiting room.
         *
         * @param passenger passenger identifier to add
         * @throws IllegalArgumentException if the waiting room already contains this identifier
         */
        void checkIn(PassengerId passenger) {
            if (waitingRoom.contains(passenger)) {
                throw new IllegalArgumentException("Passenger with this ID already exists in the waiting room");
            }
            waitingRoom.add(passenger);
        }
        /**
         * Attempts to board every passenger in the waiting room.
         * A passenger's boarding failure is reported and does not prevent later attempts.
         *
         * @throws NullPointerException if this gate has no current flight or airplane
         */
        void startBoarding() {
            for (PassengerId passenger : waitingRoom) {
                try {
                    currentFlight.plane.boardPassenger(passenger);
                } catch (IllegalStateException | IllegalArgumentException e) {
                    System.out.println("Could not board passenger " + passenger + ": " + e.getMessage());
                }
            }
        }
        /**
         * Creates a gate with the specified number.
         *
         * @param num gate number
         */
        public Gate(int num) {
            gateNum = num;
        }
    }

    /**
     * Creates a terminal and numbers its gates from one through {@code gateCount}.
     *
     * @param id terminal identifier
     * @param gateCount number of gates to create
     */
    Terminal (int id, int gateCount) {
        terminalID = id;
        for (int i = 0; i < gateCount; i++) {
            gates.add(new Gate(i + 1));
        }
    }
}
