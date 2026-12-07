package com.Front.web;

import com.Front.model.Passenger;
import com.sun.net.httpserver.HttpExchange;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/** Remembers who is logged in, by a random token kept in a cookie. In memory only: a restart logs everyone out. */
class SessionStore {
    private static final String COOKIE = "sid";

    private final Map<String, Passenger> sessions = new HashMap<>();
    private final SecureRandom random = new SecureRandom();

    /** Creates a new session and returns its token (a fresh one every login). */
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

    /** The logged-in passenger for this request, or null. */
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
