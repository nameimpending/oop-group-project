package com.Front.ui;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

import com.Backend.Airplane.Seat;
import com.Backend.Flight;
import com.Front.model.ModelExceptions;
import com.Front.model.Passenger;
import com.Front.model.Ticket;
import com.Front.service.AccountManager;
import com.Front.service.AirportGateway;
import com.Front.service.BookingService;
import com.Front.service.CheckInService;
import com.Front.service.ServiceExceptions;

public class ConsoleMenu {
    private enum Visible { ALWAYS, LOGGED_OUT, LOGGED_IN }
    private record Item(String label, Visible when, Runnable action) {}

    private final AccountManager accounts;
    private final BookingService booking;
    private final CheckInService checkIn;
    private final AirportGateway gateway;
    private final Session session;
    private final InputReader in;
    private boolean running = true;

   
    private final List<Item> items; // filled in by the constructor, once every field is assigned

    /**
     * Text-based menu interface for passenger actions (account registration/login,
     * deposits, flight search and booking, ticket viewing/cancellation, and check-in)[cite: 28].
     *
     * <p>Filters menu entries based on {@link Session} login state and delegates
     * domain operations to {@link AccountManager}, {@link BookingService},
     * {@link CheckInService}, and {@link AirportGateway}[cite: 22, 23, 24, 28, 31].
     */
    public ConsoleMenu(AccountManager accounts, BookingService booking, CheckInService checkIn,
                       AirportGateway gateway, Session session, InputReader in) {
        this.accounts = accounts; this.booking = booking; this.checkIn = checkIn;
        this.gateway = gateway;   this.session = session; this.in = in;
        
         // The whole menu. Add a feature by adding one line here and one method below.
        this.items = List.of(
            new Item("Register",        Visible.LOGGED_OUT, this::register),
            new Item("Log in",          Visible.LOGGED_OUT, this::login),
            new Item("Deposit money",   Visible.LOGGED_IN,  this::deposit),
            new Item("Search and book", Visible.LOGGED_IN,  this::bookFlight),
            new Item("My tickets",      Visible.LOGGED_IN,  this::showTickets),
            new Item("Cancel a ticket", Visible.LOGGED_IN,  this::cancelTicket),
            new Item("Check in",        Visible.LOGGED_IN,  this::checkInForFlight),
            new Item("Log out",         Visible.LOGGED_IN,  session::logOut),
            new Item("Quit",            Visible.ALWAYS,     () -> running = false));
    }

    /**
     * Starts the console menu loop until the user quits or input closes[cite: 28].
     *
     * <p>Catches user-facing UI, model, and service exceptions, as well as backend
     * {@link IllegalStateException} / {@link IllegalArgumentException} errors,
     * printing messages without terminating the session loop[cite: 13, 27, 28, 32].
     */
    public void run() {
        System.out.println("=== Airport Program ===");
        while (running) {
            List<Item> visible = visibleItems();
            printMenu(visible);
            try {
                int choice = in.readInt("Choose", 1, visible.size());
                visible.get(choice - 1).action().run();
            } catch (UiExceptions.InputClosedException e) {
                running = false;                                  // Ctrl+D / Ctrl+Z quits cleanly
            } catch (ModelExceptions.ModelException | ServiceExceptions.ServiceException
                     | UiExceptions.UiException e) {
                System.out.println("Error: " + e.getMessage());   // every message is written for the user
            }
            // When the backend adds BackendExceptions.BackendException, add it to the catch above.
        }
        System.out.println("Goodbye.");
    }

    // ---- actions ----

    private void register() {
        Passenger p = accounts.register(in.readLine("Full name"), in.readLine("Username"),
                                        in.readPassword("Password"));
        session.logIn(p); // registering logs you in
        System.out.println("Welcome, " + p.getName() + "!");
    }

    private void login() {
        accounts.login(in.readLine("Username"), in.readPassword("Password"))
                .ifPresentOrElse(session::logIn,
                        () -> System.out.println("Wrong username or password."));
    }

    private void deposit() {
        Passenger me = session.require();
        me.deposit(in.readMoney("Amount to add"));
        System.out.println("Balance: " + MoneyFormatter.format(me.getBalance()));
    }

    /**
     * Searches flights by origin, destination, and date, lets the user pick a
     * flight and available seat, and books a {@link Ticket} for the active user[cite: 15, 22, 23, 28].
     *
     * @throws UiExceptions.NotLoggedInException if no user is currently logged in[cite: 28, 31, 32]
     */
    private void bookFlight() {
        Passenger me = session.require();
        List<Flight> flights = gateway.searchFlights(
                in.readLine("From"), in.readLine("To"), in.readDate("Date"));
        if (flights.isEmpty()) { System.out.println("No flights found."); return; }

        Flight flight = pick("Flights", flights, gateway::describeFlight);
        List<Seat> seats = gateway.availableSeats(flight);
        if (seats.isEmpty()) { System.out.println("That flight is full."); return; }

        Seat seat = pick("Seats", seats, s ->
                gateway.describeSeat(s) + "  " + MoneyFormatter.format(gateway.priceFor(flight, s)));
        Ticket ticket = booking.book(me, flight, seat);
        System.out.println("Booked! Confirmation code: " + ticket.confirmationCode());
    }

    private void showTickets() {
        List<Ticket> tickets = session.require().getTickets();
        if (tickets.isEmpty()) { System.out.println("No tickets yet."); return; }
        tickets.forEach(t -> System.out.println(describe(t)));
    }

    /**
     * Prompts for confirmation and cancels one of the current passenger's tickets,
     * displaying the refunded amount[cite: 23, 28, 30].
     */
    private void cancelTicket() {
        Passenger me = session.require();
        Ticket ticket = pickTicket(me);
        if (!in.readLine("Cancel " + ticket.confirmationCode() + "? (y/n)").equalsIgnoreCase("y")) return;
        BigDecimal refund = booking.cancel(me, ticket);
        System.out.println("Cancelled. Refunded " + MoneyFormatter.format(refund));
    }

    private void checkInForFlight() {
        Passenger me = session.require();
        checkIn.checkIn(me, pickTicket(me));
        System.out.println("Checked in.");
    }

    // ---- helpers ----

    private Ticket pickTicket(Passenger me) {
        if (me.getTickets().isEmpty()) throw new UiExceptions.InvalidInputException("You have no tickets");
        return pick("Your tickets", me.getTickets(), this::describe);
    }

    private String describe(Ticket t) {
        return t.confirmationCode() + "  " + gateway.describeFlight(t.flight()) + "  seat "
                + gateway.describeSeat(t.seat()) + "  paid " + MoneyFormatter.format(t.pricePaid());
    }

    /** Numbered list, returns the chosen element. Reused by every "pick one" screen. */
    private <T> T pick(String title, List<T> options, Function<T, String> label) {
        System.out.println(title + ":");
        for (int i = 0; i < options.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + label.apply(options.get(i)));
        }
        return options.get(in.readInt("Choose", 1, options.size()) - 1);
    }

    private List<Item> visibleItems() {
        return items.stream().filter(i -> i.when() == Visible.ALWAYS
                || (i.when() == Visible.LOGGED_IN) == session.isLoggedIn()).toList();
    }

    private void printMenu(List<Item> visible) {
        System.out.println();
        for (int i = 0; i < visible.size(); i++) {
            System.out.println((i + 1) + ". " + visible.get(i).label());
        }
    }
}