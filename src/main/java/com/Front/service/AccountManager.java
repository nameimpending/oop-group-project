package com.Front.service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import com.Backend.PassengerId;
import com.Front.service.Account;
import com.Front.model.Passenger;

/** Registration and login. Storage is a Map for now; swap it for a file/DB without touching callers. */
public class AccountManager {
    private static final Pattern USERNAME_RULE = Pattern.compile("[a-z0-9_]{3,20}");
    private static final int MIN_PASSWORD_LENGTH = 8;
    // Checked against when a username doesn't exist, so a miss takes as long as a wrong password.
    private static final String DUMMY_HASH = PasswordHasher.hash("not-a-real-password");
    private final Map<PassengerId, Passenger> byPassengerId = new HashMap<>();
    private final Map<String, Account> accounts = new HashMap<>(); // normalized username -> account

    /**
     * Creates the Passenger and its Account.
     * @throws ServiceExceptions.InvalidRegistrationException if the name, username or password breaks a rule
     * @throws ServiceExceptions.UsernameTakenException if the username is already registered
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
    
    /** Turns the backend's ID back into a Passenger. Empty if no such passenger is registered. */
    public Optional<Passenger> findByPassengerId(PassengerId id) {
        return Optional.ofNullable(byPassengerId.get(id));
    }
}