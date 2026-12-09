package com.Backend;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * The passengerId is used to safely store a representation of and board passengers in the other backend functions, rather than implementing the Frontend Passenger class.
 *
 * @param value unique passenger identifier value
 */
public record PassengerId(int value) {
    private static final AtomicInteger NEXT = new AtomicInteger(1);

    /**
     * The only way to create a new ID.
     *
     * @return a newly allocated passenger identifier
     */
    public static PassengerId next() { return new PassengerId(NEXT.getAndIncrement()); }
}