package com.Front.ui;

/** Every exception the console UI can throw. */
public final class UiExceptions {
    private UiExceptions() {}

    public abstract static class UiException extends RuntimeException {
        protected UiException(String message) { super(message); }
    }

    /** User typed something unusable (letters for a number, an empty field, an unknown menu option). */
    public static class InvalidInputException extends UiException {
        public InvalidInputException(String message) { super(message); }
    }

    /** An action that needs a logged-in user was attempted without one. */
    public static class NotLoggedInException extends UiException {
        public NotLoggedInException() { super("Please log in first"); }
    }

    public static class InputClosedException extends UiException {
        public InputClosedException() { super("Input closed"); }
    }
}