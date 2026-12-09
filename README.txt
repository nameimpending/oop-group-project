Requirement / Failure Case	        Implementing Class(es)	        Automated Test Coverage
========================================================================================================
User registration &                 	AccountManager          AccountManagerTest, AccountApiTest
duplicate/invalid                       PasswordHasher
input rejection, 	

Login authentication           AccountManager, ApiHandler     AccountManagerTest, AccountApiTest
 & session                            SessionStore,
 cookie handling	

Positive balance deposits & 
invalid amount rejection             Passenger, ApiHandler               DepositApiTest

Flight search with exact 
& blank/optional filters     BackendAirportGateway, ApiHandler        BackendAirportGatewayTest, FlightApiTest

Dynamic fare calculation
 (base, distance, seat)      PricingService,BackendAirportGatewayTest       BackendAirportGateway

Seat reservation & 
double-booking prevention      BackendAirportGateway, Airplane      BackendAirportGatewayTest

Booking atomicity 
(seat released on insufficient)    BookingService, Passenger        BookingServiceTest.failedPaymentReleasesTheSeat

Ticket cancellation, 
seat release & balance refund       BookingService, Passenger           BookingServiceTest.cancelRefundsReleasesAndRemoves

Unauthorized ticket 
cancellation rejection                    BookingService             BookingServiceTest.cancellingSomeoneElsesTicketIsRejected

Static asset serving &
 path-traversal blocking                  StaticHandler         StaticFilesTest, RequestHandlingTest
Admin flight scheduling, 
takeoff & JSON persistence           AdminPanel, AirportRegistry         AdminPanelTest, AirportRegistryTest