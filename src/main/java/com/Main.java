package com;

import java.io.IOException;

import com.Backend.AirportRegistry;
import com.Backend.BackendAirportGateway;
import com.Backend.DemoData;
import com.Backend.PricingService;
import com.Front.service.AccountManager;
import com.Front.service.AirportGateway;
import com.Front.service.BookingService;
import com.Front.service.CheckInService;
import com.Front.ui.ConsoleMenu;
import com.Front.ui.InputReader;
import com.Front.ui.Session;
import com.Front.web.ApiHandler;
import com.Front.web.WebServer;

/** Wires everything together. Run with --web for the website, with no argument for the console menu. */
public class Main {
    public static void main(String[] args) throws IOException {
        AirportRegistry registry = new AirportRegistry();
        DemoData.load(registry);
        AirportGateway gateway = new BackendAirportGateway(registry, new PricingService());

        AccountManager accounts = new AccountManager();
        BookingService booking = new BookingService(gateway);
        CheckInService checkIn = new CheckInService(gateway);

        if (args.length > 0 && args[0].equals("--web")) {
            new WebServer(8080, new ApiHandler(accounts, booking, checkIn, gateway)).start();
            System.out.println("Open http://localhost:8080");   // the server thread keeps the program running
            return;
        }
        new ConsoleMenu(accounts, booking, checkIn, gateway, new Session(), new InputReader(System.in)).run();
    }
}