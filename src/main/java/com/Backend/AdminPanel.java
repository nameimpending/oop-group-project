package com.Backend;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
    public AdminPanel(AirportRegistry airports) {
        this.airports = airports;
    }

    //region User Input/choice handling
    public void AdminTerminal() {

    }

    //endregion
    //region Admin Functions
    public void ScheduleFlight() {
        //TODO: Interface for user to supply info here
        Flight flight = new Flight.Builder()
                .build();
    }

    public void RegisterPlane() {
        // Register a plane for an airport
    }

    public void RegisterAirport() {

    }

    public void EditAirport(Airport airport) {
        // add terminals and runways
    }

    //endregion

    //region Read/Write

    public record AppData(
            List<AirportData> airports,
            List<AirplaneData> airplanes,
            List<TerminalData> terminals,
            List<FlightData> flights
    ) {}

    public record FlightData(
            int flightNumber,
            String departure,
            String arrival,
            String departureTime,
            String arrivalTime
    ) {}

    //TODO: Fill in data

    public record AirportData(

    ) {}

    public record AirplaneData(

    ) {}

    public record TerminalData(

    ) {}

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
