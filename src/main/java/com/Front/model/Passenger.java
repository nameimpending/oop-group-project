package com.Front.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.Backend.PassengerId;   

/** A customer. Holds money and purchased tickets; login details live in Account, not here. */
public class Passenger {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1); // auto-ID source

    private final int customerid;
    private final String name;
    private BigDecimal balance = BigDecimal.ZERO;
    private final List<Ticket> tickets = new ArrayList<>();
    private final PassengerId passengerId = PassengerId.next();

    public Passenger(String name) {
        this.customerid = NEXT_ID.getAndIncrement();
        this.name = name;
    }

    public int getCustomerId()    { return customerid; }
    public String getName()       { return name; }
    public BigDecimal getBalance() { return balance; }
    public PassengerId getPassengerId() { return passengerId; }

    /** Read-only view so outside code must go through addTicket(). */
    public List<Ticket> getTickets() { return Collections.unmodifiableList(tickets); }

    public void deposit(BigDecimal amount) {
        if (amount.signum() <= 0) throw new ModelExceptions.InvalidAmountException("Deposit must be positive");
        balance = balance.add(amount);
    }

    /** Deducts the amount, or throws and leaves the balance untouched. */
    public void charge(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new ModelExceptions.InsufficientFundsException(amount, balance);
        }
        balance = balance.subtract(amount);
    }

    public void addTicket(Ticket ticket) { tickets.add(ticket); }
    public boolean removeTicket(Ticket ticket) { return tickets.remove(ticket); }
}