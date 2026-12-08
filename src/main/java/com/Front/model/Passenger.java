package com.Front.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.Backend.PassengerId;   

/**
 * Customer account entity holding balance and issued {@link Ticket} records[cite: 14, 15].
 */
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

    /**
     * Adds a positive amount to the passenger's balance[cite: 14].
     *
     * @throws ModelExceptions.InvalidAmountException if {@code amount} is zero or
     *         negative[cite: 13, 14]
     */
    public void deposit(BigDecimal amount) {
        if (amount.signum() <= 0) throw new ModelExceptions.InvalidAmountException("Deposit must be positive");
        balance = balance.add(amount);
    }

    /**
     * Deducts {@code amount} from the balance, leaving it unchanged if funds are
     * insufficient[cite: 14].
     *
     * @throws ModelExceptions.InsufficientFundsException if {@code balance < amount}[cite: 13, 14]
     */
    public void charge(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new ModelExceptions.InsufficientFundsException(amount, balance);
        }
        balance = balance.subtract(amount);
    }

    public void addTicket(Ticket ticket) { tickets.add(ticket); }
    public boolean removeTicket(Ticket ticket) { return tickets.remove(ticket); }
}