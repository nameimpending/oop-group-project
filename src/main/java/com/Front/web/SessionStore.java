package com.Front.web;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import com.Front.model.Passenger;
import com.sun.net.httpserver.HttpExchange;

/**
 * Stores opaque session tokens mapped to logged-in {@link Passenger} instances
 * in memory and formats {@code HttpOnly; SameSite=Strict} session cookies[cite: 14, 17].
 */
class SessionStore {
    private static final String COOKIE = "sid";

    private final Map<String, Passenger> sessions = new HashMap<>();
    private final SecureRandom random = new SecureRandom();

    /**
     * Generates a random URL-safe session token for {@code passenger} and records
     * it in the active session map[cite: 14, 17].
     */
    String start(Passenger passenger) {
        byte[] raw = new byte[32];                       // 256 bits: not guessable
        random.nextBytes(raw);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        sessions.put(token, passenger);
        return token;
    }

    void end(HttpExchange ex) {
        String token = tokenOf(ex);
        if (token != null) sessions.remove(token);
    }

    /**
     * Resolves the authenticated {@link Passenger} from the request's session
     * cookie, or returns {@code null} if missing or invalid[cite: 14, 17].
     */
    Passenger userFor(HttpExchange ex) {
        String token = tokenOf(ex);
        return token == null ? null : sessions.get(token);
    }

    // HttpOnly: scripts cannot read it. SameSite=Strict: other sites cannot make the browser send it.
    static String setCookie(String token) { return COOKIE + "=" + token + "; Path=/; HttpOnly; SameSite=Strict"; }
    static String clearCookie()           { return COOKIE + "=; Path=/; Max-Age=0; HttpOnly; SameSite=Strict"; }

    private String tokenOf(HttpExchange ex) {
        String header = ex.getRequestHeaders().getFirst("Cookie");
        if (header == null) return null;
        for (String part : header.split(";")) {
            String[] kv = part.trim().split("=", 2);
            if (kv.length == 2 && kv[0].equals(COOKIE)) return kv[1];
        }
        return null;
    }
}
