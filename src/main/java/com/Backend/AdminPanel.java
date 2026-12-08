package com.Backend;

import com.Front.ui.InputReader;
import com.Front.ui.UiExceptions;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 This panel is used for managing internal info about the airport that shouldn't be
 accessed/changed on the user side.
 Allows you to add and edit information about the available airports and the classes they contain.
 **/
public class AdminPanel {

    // Read from and write to data files that the frontend can also use
    private static final Path APP_DATA_FILE = Path.of("data", "airport-data.json");
    private static final ObjectMapper JSON = new ObjectMapper();

    private final AirportRegistry airports;
    private final InputReader in;
    private final Path appDataFile;
    private boolean running;

    public AdminPanel(AirportRegistry airports, InputReader in) {
        this(airports, in, APP_DATA_FILE);
    }

    AdminPanel(AirportRegistry airports, InputReader in, Path appDataFile) {
        this.airports = airports;
        this.in = in;
        this.appDataFile = appDataFile;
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
        System.out.println("8. Takeoff flight");
        System.out.println("9. Exit");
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
            case 8 -> takeoffFlight();
            case 9 -> running = false;
            default -> throw new UiExceptions.InvalidInputException("Choose an option from 1 to 9");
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

    private float readRunwayLength() {
        String input = readRequiredText("Runway length (meters)");
        final float length;
        try {
            length = Float.parseFloat(input);
        } catch (NumberFormatException e) {
            throw new UiExceptions.InvalidInputException("Runway length must be a positive number");
        }

        if (!Float.isFinite(length) || length <= 0) {
            throw new UiExceptions.InvalidInputException("Runway length must be a positive number");
        }
        return length;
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
        return in.readInt("Choose", 1, 9);
    }

    //endregion
    //region Admin Functions

    private void saveCurrentData() {
        try {
            saveData(toAppData());
            System.out.println("Data saved successfully.");
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    private void takeoffFlight() {
        List<Flight> scheduledFlights = airports.getAirports().stream()
                .flatMap(airport -> airport.listFlights().stream())
                .filter(flight -> flight.status == Flight.FlightStatus.SCHEDULED)
                .toList();

        if (scheduledFlights.isEmpty()) {
            System.out.println("No scheduled flights are available for takeoff.");
            return;
        }

        System.out.println("Scheduled flights:");
        for (int i = 0; i < scheduledFlights.size(); i++) {
            Flight flight = scheduledFlights.get(i);
            System.out.println((i + 1) + ". Flight " + flight.flightNumber
                    + " | " + flight.departureLocation.name
                    + " -> " + flight.arrivalLocation.name);
        }

        Flight flight = scheduledFlights.get(
                in.readInt("Choose flight", 1, scheduledFlights.size()) - 1);

        Airport departureAirport = airports.getAirports().stream()
                .filter(airport -> airport.airportLocation == flight.departureLocation)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No registered departure airport found for flight " + flight.flightNumber));

        Terminal.Gate departureGate = flight.departureTerminal == null
                ? null
                : flight.departureTerminal.gates.stream()
                        .filter(gate -> gate.currentFlight == flight)
                        .findFirst()
                        .orElse(null);
        if (departureGate == null) {
            System.out.println("Flight has no assigned departure gate.");
            return;
        }

        try {
            departureGate.startBoarding();
            Airport.Runway runway = departureAirport.findAvailableRunway(0f);
            flight.plane.takeoff(runway, flight);

            departureGate.currentFlight = null;

            System.out.println("Flight " + flight.flightNumber + " has taken off.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.out.println("Could not take off flight "
                    + flight.flightNumber + ": " + e.getMessage());
        }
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

        long nextFlightNumber = registeredAirports.stream()
                .flatMap(airport -> airport.listFlights().stream())
                .mapToLong(flight -> flight.flightNumber)
                .max()
                .orElse(0) + 1;
        if (nextFlightNumber > Integer.MAX_VALUE) {
            System.out.println("Could not schedule flight: no flight numbers remain.");
            return;
        }
        int flightNumber = (int) nextFlightNumber;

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

        LocalDateTime departureTime = readDateTime("Departure time");
        LocalDateTime arrivalTime = readDateTime("Arrival time");

        Terminal departureTerminal = chooseDepartureTerminal(departureAirport);
        if (departureTerminal == null) return;

        Terminal.Gate departureGate = chooseAvailableGate(departureTerminal);
        if (departureGate == null) return;

        try {
            Flight flight = new Flight.Builder()
                    .plane(airplane)
                    .route(departureAirport.airportLocation, arrivalAirport.airportLocation)
                    .times(departureTime, arrivalTime)
                    .terminals(departureTerminal, null)
                    .departureGateNumber(departureGate.gateNum)
                    .flightNumber(flightNumber)
                    .build();
            departureAirport.addFlight(flight);
            departureGate.currentFlight = flight;
            System.out.println("Scheduled flight " + flightNumber + " from "
                    + departureAirport.iataCode + " to " + arrivalAirport.iataCode + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not schedule flight: " + e.getMessage());
        }
    }

    private Terminal chooseDepartureTerminal(Airport airport) {
        List<Terminal> available = airport.terminals.stream()
                .filter(terminal -> terminal.gates.stream()
                        .anyMatch(gate -> gate.currentFlight == null))
                .toList();

        if (available.isEmpty()) {
            System.out.println("No terminals have an available gate at this airport.");
            return null;
        }

        System.out.println("Departure terminals with available gates:");
        for (int i = 0; i < available.size(); i++) {
            Terminal terminal = available.get(i);
            long openGates = terminal.gates.stream()
                    .filter(gate -> gate.currentFlight == null)
                    .count();
            System.out.println((i + 1) + ". Terminal " + terminal.terminalID
                    + " (" + openGates + " gates available)");
        }

        return available.get(in.readInt(
                "Choose departure terminal", 1, available.size()) - 1);
    }

    private Terminal.Gate chooseAvailableGate(Terminal terminal) {
        List<Terminal.Gate> available = terminal.gates.stream()
                .filter(gate -> gate.currentFlight == null)
                .toList();

        if (available.isEmpty()) {
            System.out.println("No gates are available in this terminal.");
            return null;
        }

        System.out.println("Available gates:");
        for (int i = 0; i < available.size(); i++) {
            System.out.println((i + 1) + ". Gate " + available.get(i).gateNum);
        }

        return available.get(in.readInt("Choose departure gate", 1, available.size()) - 1);
    }

    private void registerAirport() {
        String name = readRequiredText("Airport name");
        String iataCode = readRequiredText("IATA code").toUpperCase();
        String city = readRequiredText("City");

        double latitude = readCoordinate("Latitude", -90, 90);
        double longitude = readCoordinate("Longitude", -180, 180);

        int terminalId = in.readPositiveInt("ID for first terminal");
        int gateCount = in.readPositiveInt("Number of gates");
        int runwayId = in.readPositiveInt("ID for first runway");
        float runwayLength = readRunwayLength();

        try {
            Location location = new Location(city, latitude, longitude);
            Airport airport = new Airport(name, iataCode, location);
            airport.addTerminal(new Terminal(terminalId, gateCount));
            airport.addRunway(airport.new Runway(runwayId, runwayLength));
            airports.addAirport(airport);
            System.out.println("Registered " + name + " (" + iataCode
                    + ") with terminal " + terminalId + " and runway " + runwayId + ".");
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
        int gateCount = in.readPositiveInt("Number of gates");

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
        float length = readRunwayLength();

        try {
            Airport.Runway runway = airport.new Runway(id, length);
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
    private AppData loadData() throws IOException {
        if (Files.notExists(appDataFile)) {
            return new AppData(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }

        return JSON.readValue(appDataFile.toFile(), AppData.class);
    }

    private void saveData(AppData data) throws IOException {
        Files.createDirectories(appDataFile.getParent());
        JSON.writerWithDefaultPrettyPrinter()
                .writeValue(appDataFile.toFile(), data);
    }

    /* Function that creates an AirportRegistry from the saved data to use for the program. */
    private static AirportRegistry toAirportRegistry(AppData data) {
        AirportRegistry registry = new AirportRegistry();
        Map<String, Airport> airportsByIata = new HashMap<>();
        Map<Integer, Airplane> airplanesById = new HashMap<>();

        for (AirportData saved : data.airports()) {
            Airport airport = new Airport(
                    saved.name(),
                    saved.iataCode(),
                    new Location(saved.city(), saved.latitude(), saved.longitude()));

            for (TerminalData terminal : saved.terminals()) {
                airport.addTerminal(new Terminal(terminal.id(), terminal.gateCount()));
            }

            for (RunwayData runway : saved.runways()) {
                airport.addRunway(airport.new Runway(runway.id(), runway.length()));
            }

            registry.addAirport(airport);
            airportsByIata.put(airport.iataCode, airport);
        }

        for (AirplaneData saved : data.airplanes()) {
            Airplane airplane = new Airplane(
                    saved.id(), saved.name(), saved.rows(), saved.columns());

            registry.addAirplane(airplane);
            airplanesById.put(airplane.getId(), airplane);
        }

        for (FlightData saved : data.flights()) {
            Airport departure = airportsByIata.get(saved.departureIata());
            Airport arrival = airportsByIata.get(saved.arrivalIata());
            Airplane airplane = airplanesById.get(saved.airplaneId());

            if (departure == null || arrival == null || airplane == null) {
                throw new IllegalStateException(
                        "Flight " + saved.flightNumber()
                                + " refers to an unknown airport or airplane");
            }

            if (saved.departureTerminalId() == null || saved.departureGateNumber() == null) {
                throw new IllegalStateException(
                        "Flight " + saved.flightNumber()
                                + " must have a departure terminal and gate assignment");
            }

            Terminal departureTerminal = departure.terminals.stream()
                    .filter(terminal -> terminal.terminalID == saved.departureTerminalId())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Flight " + saved.flightNumber()
                                    + " refers to an unknown departure terminal"));

            Terminal.Gate departureGate = departureTerminal.gates.stream()
                    .filter(gate -> gate.gateNum == saved.departureGateNumber())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Flight " + saved.flightNumber()
                                    + " refers to an unknown departure gate"));

            Flight.FlightStatus status = saved.status() == null
                    ? Flight.FlightStatus.SCHEDULED
                    : Flight.FlightStatus.valueOf(saved.status());

            if (holdsDepartureGate(status) && departureGate.currentFlight != null) {
                throw new IllegalStateException(
                        "Departure gate is assigned to multiple flights at " + departure.iataCode);
            }

            Flight flight = new Flight.Builder()
                    .plane(airplane)
                    .route(departure.airportLocation, arrival.airportLocation)
                    .times(
                            LocalDateTime.parse(saved.departureTime()),
                            LocalDateTime.parse(saved.arrivalTime()))
                    .terminals(departureTerminal, null)
                    .departureGateNumber(saved.departureGateNumber())
                    .flightNumber(saved.flightNumber())
                    .build();
            flight.setStatus(status);

            departure.addFlight(flight);
            if (holdsDepartureGate(status)) {
                departureGate.currentFlight = flight;
            }
        }

        return registry;
    }

    public static AirportRegistry loadAirportRegistry(Path file) throws IOException {
        AppData data = JSON.readValue(file.toFile(), AppData.class);
        return toAirportRegistry(data);
    }

    public record AppData(
            List<AirportData> airports,
            List<AirplaneData> airplanes,
            List<FlightData> flights
    ) {}

    private AppData toAppData() {
        List<Airport> registeredAirports = airports.getAirports();

        List<AirportData> airportData = registeredAirports.stream()
                .map(airport -> new AirportData(
                        airport.airportName,
                        airport.iataCode,
                        airport.airportLocation.name,
                        airport.airportLocation.coordinates.latitude(),
                        airport.airportLocation.coordinates.longitude(),
                        airport.terminals.stream()
                                .map(terminal ->
                                        new TerminalData(terminal.terminalID, terminal.gates.size()))
                                .toList(),
                        airport.runways.stream()
                                .map(runway ->
                                        new RunwayData(runway.getId(), runway.getLength()))
                                .toList()))
                .toList();

        List<AirplaneData> airplaneData = airports.getAirplanes().stream()
                .map(airplane -> new AirplaneData(
                        airplane.getId(),
                        airplane.planeName,
                        airplane.rows,
                        airplane.cols))
                .toList();

        List<FlightData> flightData = registeredAirports.stream()
                .flatMap(airport -> airport.listFlights().stream()
                        .map(flight -> toFlightData(registeredAirports, flight)))
                .toList();

        return new AppData(airportData, airplaneData, flightData);
    }



    private String findAirportIata(List<Airport> airports, Location location) {
        return airports.stream()
                .filter(airport -> airport.airportLocation == location)
                .map(airport -> airport.iataCode)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No registered airport matches flight location " + location.name));
    }

    private static boolean holdsDepartureGate(Flight.FlightStatus status) {
        return status == Flight.FlightStatus.SCHEDULED
                || status == Flight.FlightStatus.DELAYED
                || status == Flight.FlightStatus.BOARDING;
    }

    private FlightData toFlightData(List<Airport> registeredAirports, Flight flight) {
        if (flight.departureTerminal == null || flight.departureGateNumber == null) {
            throw new IllegalStateException(
                    "Flight " + flight.flightNumber
                            + " must have a departure terminal and gate assignment before saving");
        }

        return new FlightData(
                flight.flightNumber,
                findAirportIata(registeredAirports, flight.departureLocation),
                findAirportIata(registeredAirports, flight.arrivalLocation),
                flight.plane.getId(),
                flight.departureTime.toString(),
                flight.arrivalTime.toString(),
                flight.departureTerminal.terminalID,
                flight.departureGateNumber,
                flight.status.name());
    }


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
            String arrivalTime,
            Integer departureTerminalId,
            Integer departureGateNumber,
            String status
    ) {}

    public record TerminalData(int id, int gateCount) {}
    public record RunwayData(int id, float length) {}


    //endregion

}
