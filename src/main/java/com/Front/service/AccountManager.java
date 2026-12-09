package com.Front.service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import com.Backend.PassengerId;
import com.Front.model.Passenger;

/**
 * Handles passenger registration, case-insensitive login verification, and
 * lookup by {@link PassengerId}[cite: 8, 14, 21].
 */
public class AccountManager {
    private static final Pattern USERNAME_RULE = Pattern.compile("[a-z0-9_]{3,20}");
    private static final int MIN_PASSWORD_LENGTH = 8;
    // Checked against when a username doesn't exist, so a miss takes as long as a wrong password.
    private static final String DUMMY_HASH = PasswordHasher.hash("not-a-real-password");
    private final Map<PassengerId, Passenger> byPassengerId = new HashMap<>();
    private final Map<String, Account> accounts = new HashMap<>(); // normalized username -> account

    /**
     * Registers a new {@link Passenger} and salted password hash[cite: 14, 21, 26].
     *
     * @param name display name for the passenger[cite: 14, 21]
     * @param username case-insensitive login handle (normalized to lowercase)[cite: 21]
     * @param raw or plain-text password validated against minimum length rules[cite: 21]
     * @return the newly created {@link Passenger}[cite: 14, 21]
     * @throws ServiceExceptions.InvalidRegistrationException if input rules fail[cite: 21, 27]
     * @throws ServiceExceptions.UsernameTakenException if the normalized username
     *         already exists[cite: 21, 27]
     */
    public Passenger register(String name, String username, String password) {
        String key = normalize(username);
        if (name == null || name.isBlank())        throw new ServiceExceptions.InvalidRegistrationException("Name is required");
        if (!USERNAME_RULE.matcher(key).matches()) throw new ServiceExceptions.InvalidRegistrationException(
            "Username must be 3-20 letters, digits or underscores");
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) throw new ServiceExceptions.InvalidRegistrationException(
            "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        if (accounts.containsKey(key))             throw new ServiceExceptions.UsernameTakenException();

        String passwordHash = PasswordHasher.hash(password);
        Passenger passenger = new Passenger(name.trim());
        accounts.put(key, new Account(key, passwordHash, passenger));
        byPassengerId.put(passenger.getPassengerId(), passenger);
        return passenger;
    }

    /**
     * Authenticates a username and password pair, returning the associated
     * {@link Passenger} when credentials match[cite: 14, 21].
     */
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
    
    /** Turns the backend's ID back into a Passenger. Empty if no such passenger is registered. */
    public Optional<Passenger> findByPassengerId(PassengerId id) {
        return Optional.ofNullable(byPassengerId.get(id));
    }
}