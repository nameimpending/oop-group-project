package com;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.Backend.AirportRegistry;
import com.Backend.AdminPanel;
import com.Backend.BackendAirportGateway;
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

/** Run with --admin for the admin panel, --web for the website, or no argument for the console menu. */
public class Main {
    public static void main(String[] args) throws IOException {

        Path savedData = Path.of("data", "airport-data.json");
        Path demoData = Path.of("data", "DemoData.json");
        // If airport-data.json exists, use its data, otherwise use DemoData if first running the program
        AirportRegistry registry = AdminPanel.loadAirportRegistry(
                Files.exists(savedData) ? savedData : demoData);

        if (args.length > 0 && args[0].equals("--admin")) {
            new AdminPanel(registry, new InputReader(System.in)).run();
            return;
        }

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