package com.Backend;

import java.util.concurrent.atomic.AtomicInteger;

/** A traveler as the backend sees them: just a unique key, no name, balance or login. */
public record PassengerId(int value) {
    private static final AtomicInteger NEXT = new AtomicInteger(1);

    /** The only way to create a new ID, so values can't collide. */
    public static PassengerId next() { return new PassengerId(NEXT.getAndIncrement()); }
}