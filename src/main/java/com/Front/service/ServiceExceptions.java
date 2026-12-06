package com.Front.service;

/** Every exception the service layer can throw (accounts, hashing, booking). */
public final class ServiceExceptions {
    private ServiceExceptions() {}

    public abstract static class ServiceException extends RuntimeException {
        protected ServiceException(String message) { super(message); }
        protected ServiceException(String message, Throwable cause) { super(message, cause); }
    }

    /** Bad name, username or password format. The message is written for the user to read. */
    public static class InvalidRegistrationException extends ServiceException {
        public InvalidRegistrationException(String message) { super(message); }
    }

    public static class UsernameTakenException extends ServiceException {
        public UsernameTakenException() { super("Username already taken"); }
    }

    /** Wraps the JDK's checked exception so callers never see it; keeps the original as the cause. */
    public static class PasswordHashingException extends ServiceException {
        public PasswordHashingException(Throwable cause) { super("Password hashing unavailable", cause); }
    }

    public static class TicketNotFoundException extends ServiceException {
        public TicketNotFoundException(String code) { super("No ticket with code " + code); }
    }
}