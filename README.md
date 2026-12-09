# OOP Group Project

## Build & run
    mvn clean package
    java -jar target/oop-group-project-1.0-SNAPSHOT.jar

## Test
    mvn test


## File Distribution
    airport-project/
    ├── pom.xml
    └── src/
        ├── main/java/com/airport/
        │   ├── backend/            <- Tyr
        │   │   ├── model/          Airplane, Flight, Seat, Location, Terminal
        │   │   ├── pricing/        PriceCalculator
        │   │   └── FlightCatalog.java
        │   ├── app/                <- Daniel
        │   │   ├── model/          Passenger, Ticket (owner side)
        │   │   ├── service/        BookingService, AccountManager
        │   │   └── ui/             ConsoleMenu
        │   └── Main.java           wires everything together
        └── test/java/com/airport/  mirrors main, one test class per class



Extra:

# Airport & Flight Reservation System (`oop-group-project`)

A Java 21 object-oriented flight scheduling, airport operations, and passenger reservation application featuring both a text-based console UI and an embedded HTTP web interface.

### Backend UML Diagram: doc/backend-uml.md

## Prerequisites
- **Java:** JDK 21+
- **Build Tool:** Maven Wrapper (`.\mvnw` on Windows PowerShell / `./mvnw` on macOS/Linux)

## Project Structure
- `src/main/java/com/Main.java` — Application entry point wiring `AirportRegistry`, `DemoData`, `PricingService`, and `BackendAirportGateway`.
- `src/main/java/com/Backend/` — Core domain and backend operations (`Airport`, `Airplane`, `Flight`, `Location`, `Terminal`, `AirportRegistry`, `PricingService`, `BackendAirportGateway`, `AdminPanel`, `DemoData`).
- `src/main/java/com/Front/model/` — Customer domain models (`Passenger`, `Ticket`, `PassengerId`, `ModelExceptions`).
- `src/main/java/com/Front/service/` — Application use cases and boundary contract (`AirportGateway`, `AccountManager`, `BookingService`, `CheckInService`, `ServiceExceptions`).
- `src/main/java/com/Front/ui/` — Console menu and validated input helpers (`ConsoleMenu`, `InputReader`, `Session`, `MoneyFormatter`, `UiExceptions`).
- `src/main/java/com/Front/web/` — Built-in JDK `HttpServer` layer (`WebServer`, `ApiHandler`, `SessionStore`, `StaticHandler`).
- `src/main/resources/web/` — Browser UI assets (`index.html`, `style.css`, `app.js`).
- `src/test/java/` — JUnit 5 unit and HTTP integration tests across backend, service, and web layers.
- `data/` — Runtime JSON data directory (`DemoData.json` for initial seed data; `airport-data.json` for `AdminPanel` persistence).

## Build & Run

### 1. Run the Full Automated Test Suite
```powershell
.\mvnw test
