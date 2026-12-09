package com.Backend;

import com.Front.ui.InputReader;

/** This class is used to run the AdminPanel on its own for testing purposes. */
public class AdminPanelRunner {
    /**
     * Runs the admin panel using standard input.
     *
     * @param args command-line arguments; ignored
     */
    public static void main(String[] args) {
        AirportRegistry airports = new AirportRegistry();
        InputReader input = new InputReader(System.in);

        new AdminPanel(airports, input).run();
    }
}
