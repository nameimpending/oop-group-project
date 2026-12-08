package com.Backend;

import com.Front.ui.InputReader;

/* temp function for running admin panel on its own */
public class AdminPanelRunner {
    public static void main(String[] args) {
        AirportRegistry airports = new AirportRegistry();
        InputReader input = new InputReader(System.in);

        new AdminPanel(airports, input).run();
    }
}
