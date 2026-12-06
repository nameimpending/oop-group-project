package com;

import com.Front.service.AccountManager;
import com.Front.service.AirportGateway;
import com.Front.service.BookingService;
import com.Front.service.CheckInService;
import com.Front.service.NoBackendGateway;
import com.Front.ui.ConsoleMenu;
import com.Front.ui.InputReader;
import com.Front.ui.Session;

public class Main {
    public static void main(String[] args) {
        // Swap for the real adapter once the backend exposes its API; nothing else changes.
        AirportGateway gateway = new NoBackendGateway();

        new ConsoleMenu(new AccountManager(), new BookingService(gateway), new CheckInService(gateway),
                        gateway, new Session(), new InputReader(System.in)).run();
    }
}