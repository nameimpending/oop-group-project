# Backend UML

```mermaid
classDiagram
    class AirportRegistry
    class Airport
    class Flight
    class Airplane
    class Seat
    class Terminal
    class Gate
    class Runway
    class Location
    class PassengerId
    class AirportGateway {
        <<interface>>
    }
    class BackendAirportGateway
    class PricingService
    class AdminPanel
    class PersistenceData {
        <<records nested in AdminPanel>>
    }
    class DemoData
    class AdminPanelRunner

    AirportRegistry o-- Airport : registers
    AirportRegistry o-- Airplane : registers
    Airport *-- Flight : stores
    Airport *-- Terminal : contains
    Airport *-- Runway : contains
    Airport --> Location : located at
    Flight --> Airplane : assigned plane
    Flight --> Location : route
    Flight --> Terminal : departure and arrival
    Terminal *-- Gate : contains
    Gate --> Flight : boards
    Gate --> PassengerId : check-in list
    Airplane *-- Seat : layout
    Seat --> PassengerId : assigned traveler
    BackendAirportGateway ..|> AirportGateway
    BackendAirportGateway --> AirportRegistry
    BackendAirportGateway --> PricingService
    AdminPanel --> AirportRegistry
    AdminPanel ..> PersistenceData : loads and saves
    DemoData ..> AirportRegistry : populates
    AdminPanelRunner ..> AdminPanel : launches
```
