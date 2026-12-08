package com.Backend;

import com.Backend.AdminPanel.AppData;
import com.Backend.AdminPanel.FlightData;
import com.Front.ui.InputReader;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminPanelTest {
    @TempDir
    Path tempDir;

    private final ObjectMapper json = new ObjectMapper();

    @Test
    void choosingSaveDataWritesCurrentRegistryAsJson() throws Exception {
        Path appDataFile = tempDir.resolve("airport-data.json");

        AirportRegistry registry = new AirportRegistry();
        Airport departure = new Airport("Departure Airport", "DEP",
                new Location("Departure City", 10.0, 20.0));
        Airport arrival = new Airport("Arrival Airport", "ARR",
                new Location("Arrival City", 30.0, 40.0));
        Terminal departureTerminal = new Terminal(1, 2);
        departure.addTerminal(departureTerminal);
        registry.addAirport(departure);
        registry.addAirport(arrival);

        Airplane airplane = new Airplane(1, "Test Plane", 10, 4);
        registry.addAirplane(airplane);
        Flight flight = new Flight.Builder()
                .plane(airplane)
                .route(departure.airportLocation, arrival.airportLocation)
                .times(LocalDateTime.parse("2026-12-20T09:00"),
                        LocalDateTime.parse("2026-12-20T11:00"))
                .terminals(departureTerminal, null)
                .departureGateNumber(1)
                .flightNumber(101)
                .build();
        departure.addFlight(flight);
        departureTerminal.gates.get(0).currentFlight = flight;

        Flight departedFlight = new Flight.Builder()
                .plane(airplane)
                .route(departure.airportLocation, arrival.airportLocation)
                .times(LocalDateTime.parse("2026-12-21T09:00"),
                        LocalDateTime.parse("2026-12-21T11:00"))
                .terminals(departureTerminal, null)
                .departureGateNumber(2)
                .flightNumber(102)
                .build();
        departedFlight.setStatus(Flight.FlightStatus.DEPARTED);
        departure.addFlight(departedFlight);

        InputReader input = new InputReader(
                new ByteArrayInputStream("7\n9\n".getBytes()));
        AdminPanel panel = new AdminPanel(registry, input, appDataFile);

        panel.run();

        assertTrue(Files.exists(appDataFile));
        AppData saved = json.readValue(appDataFile.toFile(), AppData.class);
        assertEquals(2, saved.airports().size());
        assertEquals("DEP", saved.flights().getFirst().departureIata());
        assertEquals("ARR", saved.flights().getFirst().arrivalIata());
        assertEquals(1, saved.airplanes().getFirst().id());
        assertEquals(1, saved.flights().getFirst().departureGateNumber());
        assertEquals("SCHEDULED", saved.flights().getFirst().status());
        assertEquals(2, saved.flights().get(1).departureGateNumber());
        assertEquals("DEPARTED", saved.flights().get(1).status());

        AirportRegistry restored = AdminPanel.loadAirportRegistry(appDataFile);
        Terminal restoredTerminal = restored.getAirports().getFirst().terminals.getFirst();
        assertEquals(101, restoredTerminal.gates.get(0).currentFlight.flightNumber);
        assertNull(restoredTerminal.gates.get(1).currentFlight);
        assertEquals(Flight.FlightStatus.DEPARTED,
                restored.getAirports().getFirst().listFlights().get(1).status);
    }

    @Test
    void takeoffContinuesBoardingAfterPassengerFailure() {
        AirportRegistry registry = new AirportRegistry();
        Airport departure = new Airport("Departure Airport", "DEP",
                new Location("Departure City", 10.0, 20.0));
        Airport arrival = new Airport("Arrival Airport", "ARR",
                new Location("Arrival City", 30.0, 40.0));
        Terminal terminal = new Terminal(1, 1);
        departure.addTerminal(terminal);
        departure.addRunway(departure.new Runway(1, 3000));
        registry.addAirport(departure);
        registry.addAirport(arrival);

        Airplane airplane = new Airplane(1, "Test Plane", 10, 4);
        registry.addAirplane(airplane);
        PassengerId unboardablePassenger = PassengerId.next();
        PassengerId passenger = PassengerId.next();
        Airplane.Seat seat = airplane.getSeat(0, 0);
        seat.reserved = true;
        seat.inSeat = passenger;

        Flight flight = new Flight.Builder()
                .plane(airplane)
                .route(departure.airportLocation, arrival.airportLocation)
                .times(LocalDateTime.parse("2026-12-20T09:00"),
                        LocalDateTime.parse("2026-12-20T11:00"))
                .terminals(terminal, null)
                .departureGateNumber(1)
                .flightNumber(101)
                .build();
        departure.addFlight(flight);
        Terminal.Gate gate = terminal.gates.getFirst();
        gate.currentFlight = flight;
        gate.checkIn(unboardablePassenger);
        gate.checkIn(passenger);

        InputReader input = new InputReader(
                new ByteArrayInputStream("8\n1\n9\n".getBytes()));
        AdminPanel panel = new AdminPanel(registry, input,
                tempDir.resolve("airport-data.json"));

        panel.run();

        assertTrue(seat.occupied);
        assertEquals(Flight.FlightStatus.DEPARTED, flight.status);
        assertNull(gate.currentFlight);
    }

    @Test
    void schedulingAutomaticallyAssignsNextFlightNumber() {
        AirportRegistry registry = new AirportRegistry();
        Airport departure = new Airport("Departure Airport", "DEP",
                new Location("Departure City", 10.0, 20.0));
        Airport arrival = new Airport("Arrival Airport", "ARR",
                new Location("Arrival City", 30.0, 40.0));
        Terminal terminal = new Terminal(1, 2);
        departure.addTerminal(terminal);
        registry.addAirport(departure);
        registry.addAirport(arrival);

        Airplane airplane = new Airplane(1, "Test Plane", 10, 4);
        registry.addAirplane(airplane);
        Flight existingFlight = new Flight.Builder()
                .plane(airplane)
                .route(departure.airportLocation, arrival.airportLocation)
                .times(LocalDateTime.parse("2026-12-19T09:00"),
                        LocalDateTime.parse("2026-12-19T11:00"))
                .terminals(terminal, null)
                .departureGateNumber(1)
                .flightNumber(101)
                .build();
        departure.addFlight(existingFlight);
        existingFlight.setStatus(Flight.FlightStatus.DEPARTED);

        InputReader input = new InputReader(new ByteArrayInputStream(
                "1\n1\n1\n1\n2026-12-20T09:00\n2026-12-20T11:00\n1\n1\n9\n"
                        .getBytes()));
        AdminPanel panel = new AdminPanel(registry, input,
                tempDir.resolve("airport-data.json"));

        panel.run();

        assertEquals(102, departure.listFlights().get(1).flightNumber);
    }

}
