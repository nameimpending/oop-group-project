package com.Front.web;

import java.io.IOException;   // change to com.Backend.Seat once it is a top-level type
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

/**
 * HTTP JSON API handler for web requests under {@code /api/}[cite: 16, 19].
 *
 * <p>Translates HTTP requests into calls on {@link AccountManager},
 * {@link BookingService}, {@link CheckInService}, and {@link AirportGateway}[cite: 16].
 * Maintains in-memory session cookies via {@link SessionStore}, transient flight ID
 * mappings ({@code flightsById} / {@code idsByFlight}), and a set of checked-in
 * confirmation codes[cite: 16, 17].
 */
public class ApiHandler implements HttpHandler {
    private static final Gson GSON = new Gson();

    /** One endpoint. Whatever it returns is sent back as JSON. */
    @FunctionalInterface private interface Route { Object handle(Request r) throws Exception; }

    /** A failure with an HTTP status; the message is shown to the user as is. */
    private static class HttpError extends RuntimeException {
        final int status;
        HttpError(int status, String message) { super(message); this.status = status; }
    }

    /** Everything an endpoint needs about the incoming call. */
    private record Request(HttpExchange exchange, JsonObject body, Passenger user) {
        Passenger requireUser() {
            if (user == null) throw new HttpError(401, "Please log in first");
            return user;
        }
        /** A field from the JSON body ("" if missing). */
        String field(String key) {
            JsonElement e = body.get(key);
            return (e == null || e.isJsonNull()) ? "" : e.getAsString();
        }
        /** A value from the URL query string ("" if missing). */
        String param(String key) {
            String query = exchange.getRequestURI().getRawQuery();
            if (query == null) return "";
            for (String pair : query.split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv[0].equals(key)) return kv.length == 2 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            }
            return "";
        }
    }

    private final AccountManager accounts;
    private final BookingService booking;
    private final CheckInService checkIn;
    private final AirportGateway gateway;
    private final SessionStore sessions = new SessionStore();
    private final Map<String, Route> routes = new HashMap<>();

    // The browser refers to flights by a small number; these maps translate it to the backend's Flight.
    private final Map<Integer, Flight> flightsById = new HashMap<>();
    private final Map<Flight, Integer> idsByFlight = new IdentityHashMap<>();
    // The backend has no "is checked in" query yet, so the web layer remembers which tickets were checked in.
    private final Set<String> checkedIn = new HashSet<>();

    public ApiHandler(AccountManager accounts, BookingService booking, CheckInService checkIn, AirportGateway gateway) {
        this.accounts = accounts; this.booking = booking; this.checkIn = checkIn; this.gateway = gateway;

        routes.put("GET /api/me",              r -> view(r.requireUser()));
        routes.put("POST /api/register",       this::register);
        routes.put("POST /api/login",          this::login);
        routes.put("POST /api/logout",         this::logout);
        routes.put("POST /api/deposit",        this::deposit);
        routes.put("GET /api/flights",         this::flights);
        routes.put("GET /api/seats",           this::seats);
        routes.put("POST /api/book",           this::book);
        routes.put("GET /api/tickets",         this::tickets);
        routes.put("POST /api/tickets/cancel", this::cancel);
        routes.put("POST /api/tickets/checkin", this::checkInTicket);
    }

    // ---- endpoints ----

    private Object register(Request r) {
        return startSession(r, accounts.register(r.field("name"), r.field("username"), r.field("password")));
    }

    private Object login(Request r) {
        Passenger p = accounts.login(r.field("username"), r.field("password"))
                .orElseThrow(() -> new HttpError(401, "Wrong username or password."));
        return startSession(r, p);
    }

    private Object logout(Request r) {
        sessions.end(r.exchange());
        r.exchange().getResponseHeaders().add("Set-Cookie", SessionStore.clearCookie());
        return obj("ok", true);
    }

    private Object deposit(Request r) {
        Passenger p = r.requireUser();
        try {
            p.deposit(new BigDecimal(r.field("amount").trim())); // zero or negative -> InvalidAmountException
        } catch (NumberFormatException e) {
            throw new HttpError(400, "Enter a positive amount, e.g. 150.00");
        }
        return view(p);
    }

    /**
     * Searches flights by origin, destination, and optional date[cite: 16].
     *
     * <p>A blank {@code date} query parameter is parsed as {@code null} so the
     * gateway can treat it as an unfiltered date search[cite: 11, 16].
     */
    private Object flights(Request r) {
        List<Flight> found = gateway.searchFlights(r.param("from"), r.param("to"), parseDate(r.param("date")));
        return found.stream().map(f -> obj("id", idOf(f), "description", gateway.describeFlight(f))).toList();
    }

    private Object seats(Request r) {
        Flight f = flightFor(r.param("flight"));
        List<Map<String, Object>> seats = gateway.availableSeats(f).stream()
                .map(s -> obj("label", gateway.describeSeat(s), "price", gateway.priceFor(f, s).toPlainString()))
                .toList();
        return obj("flight", gateway.describeFlight(f), "seats", seats);
    }

    /**
     * Books a currently available seat matching {@code seat} for the authenticated
     * passenger on {@code flightId}[cite: 16, 23].
     *
     * @throws HttpError with status {@code 401} if not logged in, {@code 404} if
     *         {@code flightId} is unknown, or {@code 409} if the seat is already
     *         taken or unavailable[cite: 16]
     */
    private Object book(Request r) {
        Passenger p = r.requireUser();
        Flight f = flightFor(r.field("flightId"));
        Ticket ticket = booking.book(p, f, availableSeat(f, r.field("seat")));
        return obj("code", ticket.confirmationCode());
    }

    private Object tickets(Request r) {
        return r.requireUser().getTickets().stream().map(t -> obj(
                "code", t.confirmationCode(),
                "flight", gateway.describeFlight(t.flight()),
                "seat", gateway.describeSeat(t.seat()),
                "paid", t.pricePaid().toPlainString(),
                "checkedIn", checkedIn.contains(t.confirmationCode()))).toList();
    }
    
    /**
     * Cancels a ticket owned by the authenticated passenger and returns the refund
     * formatted as a plain decimal string[cite: 16, 23].
     */
    private Object cancel(Request r) {
        Passenger p = r.requireUser();
        BigDecimal refund = booking.cancel(p, ticketOf(p, r.field("code")));
        return obj("refund", refund.toPlainString());
    }

    private Object checkInTicket(Request r) {
        Passenger p = r.requireUser();
        Ticket ticket = ticketOf(p, r.field("code"));
        checkIn.checkIn(p, ticket);
        checkedIn.add(ticket.confirmationCode());
        return obj("ok", true);
    }

    // ---- helpers ----

    private Object startSession(Request r, Passenger p) {
        r.exchange().getResponseHeaders().add("Set-Cookie", SessionStore.setCookie(sessions.start(p)));
        return view(p);
    }

    /** What the browser may know about a passenger (never the password or the tickets' internals). */
    private static Map<String, Object> view(Passenger p) {
        return obj("name", p.getName(), "balance", p.getBalance().toPlainString(),
                   "customerId", p.getCustomerId(), "passengerId", p.getPassengerId().value());
    }

    private int idOf(Flight f) {
        return idsByFlight.computeIfAbsent(f, key -> {
            int id = flightsById.size() + 1;
            flightsById.put(id, key);
            return id;
        });
    }

    private Flight flightFor(String id) {
        try {
            Flight f = flightsById.get(Integer.parseInt(id));
            if (f != null) return f;
        } catch (NumberFormatException ignored) { /* falls through to the error below */ }
        throw new HttpError(404, "Unknown flight, please search again");
    }

    /** Looks the seat up among the currently free ones, so a taken seat can never be booked. */
    private Seat availableSeat(Flight f, String label) {
        return gateway.availableSeats(f).stream()
                .filter(s -> gateway.describeSeat(s).equals(label))
                .findFirst()
                .orElseThrow(() -> new HttpError(409, "That seat is no longer available"));
    }

    private static Ticket ticketOf(Passenger p, String code) {
        return p.getTickets().stream().filter(t -> t.confirmationCode().equals(code)).findFirst()
                .orElseThrow(() -> new ServiceExceptions.TicketNotFoundException(code));
    }

    /** Blank means "any day"; the gateway adapter should treat null as no date filter. */
    private static LocalDate parseDate(String text) {
        if (text.isBlank()) return null;
        try { return LocalDate.parse(text); }
        catch (DateTimeParseException e) { throw new HttpError(400, "Use the format yyyy-mm-dd"); }
    }

    private static Map<String, Object> obj(Object... keysAndValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) map.put((String) keysAndValues[i], keysAndValues[i + 1]);
        return map;
    }

    /**
     * Parses the incoming HTTP request, dispatches to a registered route, serializes
     * the result as JSON, and maps domain or protocol errors to HTTP status codes[cite: 16].
     *
     * <p>Expected status mappings: {@code 401} for missing/invalid auth, {@code 400}
     * for malformed JSON or model/service rule violations, {@code 409} for backend
     * state/argument conflicts ({@link IllegalStateException} /
     * {@link IllegalArgumentException}), {@code 503} for unimplemented gateway
     * operations, and {@code 500} for unexpected exceptions[cite: 16, 25].
     *
     * @param ex the active HTTP exchange
     * @throws IOException if reading the request body or writing the response fails[cite: 16]
     */

    @Override
    public void handle(HttpExchange ex) throws IOException {
        int status = 200;
        Object payload;
        try {
            Route route = routes.get(ex.getRequestMethod() + " " + ex.getRequestURI().getPath());
            if (route == null) throw new HttpError(404, "Not found");
            payload = route.handle(new Request(ex, readBody(ex), sessions.userFor(ex)));
        } catch (HttpError e) {
            status = e.status; payload = obj("error", e.getMessage());
        } catch (ModelExceptions.ModelException | ServiceExceptions.ServiceException e) {
            status = 400; payload = obj("error", e.getMessage());          // messages are written for the user
        } catch (JsonParseException e) {
            status = 400; payload = obj("error", "Bad request");
        } catch (IllegalStateException | IllegalArgumentException e) {
            status = 409; payload = obj("error", e.getMessage());          // backend rule broken
        } catch (UnsupportedOperationException e) {
            status = 503; payload = obj("error", e.getMessage());          // e.g. "Backend not connected yet"
        } catch (Exception e) {
            e.printStackTrace();                                           // details stay in the console
            status = 500; payload = obj("error", "Server error");
        }
        byte[] bytes = GSON.toJson(payload).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) { out.write(bytes); }
    }

    /** Empty body = empty object. Capped at 10 KB since every legitimate request is tiny. */
    private static JsonObject readBody(HttpExchange ex) throws IOException {
        String text = new String(ex.getRequestBody().readNBytes(10_000), StandardCharsets.UTF_8);
        if (text.isBlank()) return new JsonObject();
        try {
            return JsonParser.parseString(text).getAsJsonObject();
        } catch (IllegalStateException e) {
            throw new HttpError(400, "Bad request");
        }
    }
}
