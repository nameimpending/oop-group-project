package com.airport.Front.service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import com.airport.Front.service.Account;
import com.airport.Front.model.Passenger;

/** Registration and login. Storage is a Map for now; swap it for a file/DB without touching callers. */
public class AccountManager {
    private static final Pattern USERNAME_RULE = Pattern.compile("[a-z0-9_]{3,20}");
    private static final int MIN_PASSWORD_LENGTH = 8;
    // Checked against when a username doesn't exist, so a miss takes as long as a wrong password.
    private static final String DUMMY_HASH = PasswordHasher.hash("not-a-real-password");

    private final Map<String, Account> accounts = new HashMap<>(); // normalized username -> account

    /** Creates the Passenger and its Account. Throws IllegalArgumentException with a user-readable message. */
    public Passenger register(String name, String username, String password) {
        String key = normalize(username);
        if (name == null || name.isBlank())        throw new IllegalArgumentException("Name is required");
        if (!USERNAME_RULE.matcher(key).matches()) throw new IllegalArgumentException(
                "Username must be 3-20 letters, digits or underscores");
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) throw new IllegalArgumentException(
                "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        if (accounts.containsKey(key))             throw new IllegalArgumentException("Username already taken");

        Passenger passenger = new Passenger(name.trim());
        accounts.put(key, new Account(key, PasswordHasher.hash(password), passenger));
        return passenger;
    }

    /** Empty on any failure; the caller can't tell a bad username from a bad password. */
    public Optional<Passenger> login(String username, String password) {
        Account account = accounts.get(normalize(username));
        if(password == null) return Optional.empty();
        if (account == null) {
            PasswordHasher.verify(password, DUMMY_HASH); // burn the same time as a real check
            return Optional.empty();
        }
        return account.passwordMatches(password) ? Optional.of(account.passenger()) : Optional.empty();
    }

    /** Usernames are case-insensitive: "Alex" and "alex" are the same account. */
    private String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}