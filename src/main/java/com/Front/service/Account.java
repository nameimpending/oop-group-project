package com.airport.Front.service;

import com.airport.Front.model.Passenger; // Passenger lives in model, so it needs an import here

/**
 * Login credentials for one Passenger. Name and ID are read from the Passenger
 * rather than copied, and only a salted hash of the password is stored.
 */
public record Account(String username, String passwordHash, Passenger passenger) {
    // ...rest unchanged. PasswordHasher is in the same package, so no import is needed.

    public boolean passwordMatches(String attempt) {
        return PasswordHasher.verify(attempt, passwordHash);
    }

    /** Overridden so the hash never ends up in logs or debug output. */
    @Override
    public String toString() {
        return "Account[" + username + ", passengerId=" + passenger.getId() + "]";
    }
}