package com.Front.model;

import java.math.BigDecimal;

/** Every exception the model layer can throw. Unchecked on purpose: the menu catches and shows the message. */
public final class ModelExceptions {
    private ModelExceptions() {} // holder only, never instantiated

    /** Base type: catch this to handle any model error at once. */
    public abstract static class ModelException extends RuntimeException {
        protected ModelException(String message) { super(message); }
    }

    public static class InsufficientFundsException extends ModelException {
        public InsufficientFundsException(BigDecimal needed, BigDecimal available) {
            super("Need " + needed + " but balance is " + available);
        }
    }

    public static class InvalidAmountException extends ModelException {
        public InvalidAmountException(String message) { super(message); }
    }
}