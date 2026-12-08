package com.Front.ui;

import java.io.Console;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Wraps console/stream input and converts malformed or out-of-range entries into
 * {@link UiExceptions.InvalidInputException} (or {@link UiExceptions.InputClosedException}
 * on EOF) so menu actions stay free of parsing boilerplate[cite: 29, 32].
 */
public class InputReader {
    private final Scanner in;

    public InputReader(InputStream source) { in = new Scanner(source); }

    public String readLine(String prompt) {
        System.out.print(prompt + ": ");
        if (!in.hasNextLine()) throw new UiExceptions.InputClosedException();
        return in.nextLine().trim();
    }

    /** Hides typing when a real terminal exists; IDE consoles have none, so it falls back to visible input. */
    public String readPassword(String prompt) {
        Console console = System.console();
        if (console == null) return readLine(prompt);
        return new String(console.readPassword(prompt + ": "));
    }

    public int readInt(String prompt, int min, int max) {
        String text = readLine(prompt + " (" + min + "-" + max + ")");
        try {
            int value = Integer.parseInt(text);
            if (value >= min && value <= max) return value;
        } catch (NumberFormatException ignored) { /* falls through to the error below */ }
        throw new UiExceptions.InvalidInputException("Enter a number from " + min + " to " + max);
    }

    public int readPositiveInt(String prompt) {
        String text = readLine(prompt);
        try {
            int value = Integer.parseInt(text);
            if (value > 0) return value;
        } catch (NumberFormatException ignored) { /* falls through to the error below */ }
        throw new UiExceptions.InvalidInputException("Enter a positive whole number");
    }

    public BigDecimal readMoney(String prompt) {
        try {
            BigDecimal value = new BigDecimal(readLine(prompt));
            if (value.signum() > 0) return value;
        } catch (NumberFormatException ignored) { /* falls through */ }
        throw new UiExceptions.InvalidInputException("Enter a positive amount, e.g. 150.00");
    }

    public LocalDate readDate(String prompt) {
        try {
            return LocalDate.parse(readLine(prompt + " (yyyy-mm-dd)"));
        } catch (DateTimeParseException e) {
            throw new UiExceptions.InvalidInputException("Use the format yyyy-mm-dd");
        }
    }
}