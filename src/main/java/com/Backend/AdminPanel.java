package com.Backend;

import com.Front.ui.InputReader;
import com.Front.ui.UiExceptions;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;


/**
 This panel is used for managing internal info about the airport that shouldn't be
 accessed on the client side.
 Allows you to add and edit information about the available airports and the classes they contain.
 **/
public class AdminPanel {

    // Read from and write to data files that the frontend can also use
    private static final Path FLIGHTS_FILE = Path.of("data", "flights.json");
    private static final ObjectMapper JSON = new ObjectMapper();

    private final AirportRegistry airports;
    private final InputReader in;
    private boolean running;

    public AdminPanel(AirportRegistry airports, InputReader in) {
        this.airports = airports;
        this.in = in;
    }

    //region User Input/choice handling

    public void run() {
        running = true;
        while(running) {
            printMenu();
            try {
                handleChoice(readChoice());
            } catch (UiExceptions.InputClosedException e) {
                running = false;
            } catch (UiExceptions.InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }


    private void printMenu() {
        System.out.println();
        System.out.println("1. Schedule flight");
        System.out.println("2. Register airport");
        System.out.println("3. Register airplane");
        System.out.println("4. Edit airport");
        System.out.println("5. List flights");
        System.out.println("6. List airports");
        System.out.println("7. Save data");
        System.out.println("8. Exit");
    }
    private void handleChoice(int choice) {
        switch (choice) {
            case 1 -> scheduleFlight();
            case 2 -> registerAirport();
            case 3 -> registerPlane();
            case 4 -> editAirport();
            case 5 -> listFlights();
            case 6 -> listAirports();
            case 7 -> saveCurrentData();
            case 8 -> running = false;
            default -> throw new UiExceptions.InvalidInputException("Choose an option from 1 to 8");
        }
    }
    // Input helpers
    private String readRequiredText(String prompt) {
        String value = in.readLine(prompt);
        if (value.isBlank()) {
            throw new UiExceptions.InvalidInputException(prompt + " cannot be empty");
        }
        return value;
    }

    private double readCoordinate(String prompt, double min, double max) {
        String input = readRequiredText(prompt + " (" + min + " to " + max + ")");
        final double coordinate;
        try {
            coordinate = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            throw new UiExceptions.InvalidInputException(
                    prompt + " must be a number between " + min + " and " + max);
        }

        if (!Double.isFinite(coordinate) || coordinate < min || coordinate > max) {
            throw new UiExceptions.InvalidInputException(
                    prompt + " must be a number between " + min + " and " + max);
        }
        return coordinate;
    }

    private LocalDateTime readDateTime(String prompt) {
        String input = readRequiredText(prompt + " (yyyy-mm-ddTHH:mm)");
        try {
            return LocalDateTime.parse(input);
        } catch (DateTimeParseException e) {
            throw new UiExceptions.InvalidInputException("Use the format yyyy-mm-ddTHH:mm");
        }
    }

    private int readChoice() {
        return in.readInt("Choose", 1, 8);
    }

    //endregion
    //region Admin Functions

    private void saveCurrentData() {
        // Connect this to saveData(...) once domain-to-JSON conversion is implemented.
        System.out.println("Saving data is not wired up yet.");
    }

    private void scheduleFlight() {
        List<Airport> registeredAirports = airports.getAirports();
        List<Airplane> registeredAirplanes = airports.getAirplanes();
        if (registeredAirports.size() < 2) {
            System.out.println("Register at least two airports before scheduling a flight.");
            return;
        }
        if (registeredAirplanes.isEmpty()) {
            System.out.println("Register an airplane before scheduling a flight.");
            return;
        }

        System.out.println("Departure airports:");
        for (int i = 0; i < registeredAirports.size(); i++) {
            Airport airport = registeredAirports.get(i);
            System.out.println((i + 1) + ". " + airport.airportName + " (" + airport.iataCode + ")");
        }
        Airport departureAirport = registeredAirports.get(
                in.readInt("Choose departure airport", 1, registeredAirports.size()) - 1);

        List<Airport> destinations = registeredAirports.stream()
                .filter(airport -> airport != departureAirport)
                .toList();
        System.out.println("Arrival airports:");
        for (int i = 0; i < destinations.size(); i++) {
            Airport airport = destinations.get(i);
            System.out.println((i + 1) + ". " + airport.airportName + " (" + airport.iataCode + ")");
        }
        Airport arrivalAirport = destinations.get(
                in.readInt("Choose arrival airport", 1, destinations.size()) - 1);

        System.out.println("Airplanes:");
        for (int i = 0; i < registeredAirplanes.size(); i++) {
            Airplane airplane = registeredAirplanes.get(i);
            System.out.println((i + 1) + ". " + airplane.planeName + " (ID " + airplane.getId() + ")");
        }
        Airplane airplane = registeredAirplanes.get(
                in.readInt("Choose airplane", 1, registeredAirplanes.size()) - 1);

        int flightNumber = in.readInt("Flight number", 1, Integer.MAX_VALUE);
        LocalDateTime departureTime = readDateTime("Departure time");
        LocalDateTime arrivalTime = readDateTime("Arrival time");

        try {
            Flight flight = new Flight.Builder()
                    .plane(airplane)
                    .route(departureAirport.airportLocation, arrivalAirport.airportLocation)
                    .times(departureTime, arrivalTime)
                    .flightNumber(flightNumber)
                    .build();
            departureAirport.addFlight(flight);
            System.out.println("Scheduled flight " + flightNumber + " from "
                    + departureAirport.iataCode + " to " + arrivalAirport.iataCode + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not schedule flight: " + e.getMessage());
        }
    }

    private void registerAirport() {
        String name = readRequiredText("Airport name");
        String iataCode = readRequiredText("IATA code").toUpperCase();
        String city = readRequiredText("City");

        double latitude = readCoordinate("Latitude", -90, 90);
        double longitude = readCoordinate("Longitude", -180, 180);

        try {
            Location location = new Location(city, latitude, longitude);
            Airport airport = new Airport(name, iataCode, location);
            airports.addAirport(airport);
            System.out.println("Registered " + name + " (" + iataCode + ").");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not register airport: " + e.getMessage());
        }
    }

    private void registerPlane() {
        int id = in.readInt("Airplane ID", 1, Integer.MAX_VALUE);
        String name = readRequiredText("Airplane name");
        int rows = in.readInt("Number of rows", 1, 60);
        int columns = in.readInt("Seats per row", 1, 10);

        try {
            Airplane airplane = new Airplane(id, name, rows, columns);
            airports.addAirplane(airplane);
            System.out.println("Registered airplane " + name + " (ID " + id + ").");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not register airplane: " + e.getMessage());
        }
    }
    private void editAirport() {
        List<Airport> registeredAirports = airports.getAirports();
        if (registeredAirports.isEmpty()) {
            System.out.println("Register an airport before editing one.");
            return;
        }

        System.out.println("Airports:");
        for (int i = 0; i < registeredAirports.size(); i++) {
            Airport airport = registeredAirports.get(i);
            System.out.println((i + 1) + ". " + airport.airportName + " (" + airport.iataCode + ")");
        }

        int airportChoice = in.readInt("Choose airport", 1, registeredAirports.size());
        Airport selectedAirport = registeredAirports.get(airportChoice - 1);

        boolean editing = true;
        while (editing) {
            System.out.println();
            System.out.println("Editing " + selectedAirport.airportName);
            System.out.println("1. Add terminal");
            System.out.println("2. Add runway");
            System.out.println("3. Return to admin menu");

            int choice = in.readInt("Choose", 1, 3);
            switch (choice) {
                case 1 -> addTerminal(selectedAirport);
                case 2 -> addRunway(selectedAirport);
                case 3 -> editing = false;
            }
        }
    }

    private void addTerminal(Airport airport) {
        int id = in.readInt("Terminal ID", 1, Integer.MAX_VALUE);
        int gateCount = in.readInt("Number of gates", 1, Integer.MAX_VALUE);

        try {
            Terminal terminal = new Terminal(id, gateCount);
            airport.addTerminal(terminal);
            System.out.println("Added terminal " + id + " with " + gateCount + " gates.");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add terminal: " + e.getMessage());
        }
    }

    private void addRunway(Airport airport) {
        int id = in.readInt("Runway ID", 1, Integer.MAX_VALUE);
        double length = readCoordinate("Runway length (meters)", 0.01, Float.MAX_VALUE);

        try {
            Airport.Runway runway = airport.new Runway(id, (float) length);
            airport.addRunway(runway);
            System.out.println("Added runway " + id + " (" + length + " meters).");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add runway: " + e.getMessage());
        }
    }

    private void listFlights() {
        List<Airport> registeredAirports = airports.getAirports();

        if (registeredAirports.isEmpty()) {
            System.out.println("No airports are registered.");
            return;
        }

        boolean foundFlights = false;
        for (Airport airport : registeredAirports) {
            List<Flight> flightsAtAirport = airport.listFlights();
            if (flightsAtAirport.isEmpty()) {
                continue;
            }

            foundFlights = true;
            System.out.println();
            System.out.println(airport.airportName + " (" + airport.iataCode + "):");

            for (Flight flight : flightsAtAirport) {
                System.out.println("  Flight " + flight.flightNumber
                        + " | " + flight.departureLocation.name
                        + " -> " + flight.arrivalLocation.name
                        + " | Departs: " + flight.departureTime
                        + " | Arrives: " + flight.arrivalTime
                        + " | Status: " + flight.status);
            }
        }

        if (!foundFlights) {
            System.out.println("No flights are scheduled.");
        }
    }

    private void listAirports() {
        List<Airport> registeredAirports = airports.getAirports();
        if (registeredAirports.isEmpty()) {
            System.out.println("No airports are registered.");
            return;
        }

        System.out.println("Registered airports:");
        for (Airport airport : registeredAirports) {
            Location.GeoPoint coordinates = airport.airportLocation.coordinates;
            System.out.printf("%s (%s) | %s | Coordinates: %.5f, %.5f%n",
                    airport.airportName,
                    airport.iataCode,
                    airport.airportLocation.name,
                    coordinates.latitude(),
                    coordinates.longitude());
        }
    }

    //endregion

    //region Read/Write

    // Persistence
    private AppData loadData() throws IOException { return null; } //placeholder
    private void saveData(AppData data) throws IOException { }

    public record AppData(
            List<AirportData> airports,
            List<AirplaneData> airplanes,
            List<FlightData> flights
    ) {}

    public record AirportData(
            String name,
            String iataCode,
            String city,
            double latitude,
            double longitude,
            List<TerminalData> terminals,
            List<RunwayData> runways
    ) {}

    public record AirplaneData(int id, String name, int rows, int columns) {}

    public record FlightData(
            int flightNumber,
            String departureIata,
            String arrivalIata,
            int airplaneId,
            String departureTime,
            String arrivalTime
    ) {}

    public record TerminalData(int id, int gateCount) {}
    public record RunwayData(int id, float length) {}

    public List<FlightData> loadFlights() throws IOException {
        if (Files.notExists(FLIGHTS_FILE)) {
            return new ArrayList<>();
        }
        return JSON.readValue(FLIGHTS_FILE.toFile(), new TypeReference<>() {});
    }

    public void saveFlights(List<FlightData> flights) throws IOException {
        Files.createDirectories(FLIGHTS_FILE.getParent());
        JSON.writerWithDefaultPrettyPrinter().writeValue(FLIGHTS_FILE.toFile(), flights);
    }

    //endregion

}
