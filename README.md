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
