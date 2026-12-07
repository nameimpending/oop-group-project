package com.Backend;

import java.util.concurrent.atomic.AtomicInteger;

public record PassengerId(int value) {
    private static final AtomicInteger NEXT = new AtomicInteger(1);

    /** The only way to create a new ID **/
    public static PassengerId next() { return new PassengerId(NEXT.getAndIncrement()); }
}