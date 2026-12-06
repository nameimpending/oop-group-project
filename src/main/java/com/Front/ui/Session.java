package com.Front.ui;

import java.util.Objects;

import com.Front.model.Passenger;

/** Who is logged in right now. One place to ask, so no action re-checks on its own. */
public class Session {
    private Passenger current;

    public void logIn(Passenger passenger) { current = Objects.requireNonNull(passenger); }
    public void logOut()                   { current = null; }
    public boolean isLoggedIn()            { return current != null; }

    /** For actions that need a user; throws NotLoggedInException otherwise. */
    public Passenger require() {
        if (current == null) throw new UiExceptions.NotLoggedInException();
        return current;
    }
}