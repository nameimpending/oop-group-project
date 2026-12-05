package com.Backend;

/**
 This panel is used for managing internal info about the airport that shouldn't be
 accessed on the client side.
 Allows you to add and edit information about the available airports and the classes they contain.
 **/
public class AdminPanel {

    // Read from and write to data files that the frontend can also use

    public void ScheduleFlight() {
        //TODO: Interface for user to supply info here
        Flight flight = new Flight.Builder()
                .build();
    }
}
