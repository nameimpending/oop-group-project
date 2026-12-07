package com.Front.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.Front.service.AccountManager;
import com.Front.service.ServiceExceptions;
import org.junit.jupiter.api.Test;

class AccountManagerTest {
    // JUnit creates a new test-class instance per test, so every test starts with an empty manager
    private final AccountManager manager = new AccountManager();

    @Test
    void registerThenLoginReturnsSamePassenger() {
        var registered = manager.register("Alex Chen", "alexc", "longenough1");
        assertSame(registered, manager.login("ALEXC", "longenough1").orElseThrow()); // usernames ignore case
    }

    @Test
    void wrongPasswordFailsLogin() {
        manager.register("Alex Chen", "alexc", "longenough1");
        assertTrue(manager.login("alexc", "wrong-password").isEmpty());
    }

    @Test
    void duplicateUsernameIsRejected() {
        manager.register("Alex Chen", "alexc", "longenough1");
        assertThrows(ServiceExceptions.UsernameTakenException.class,
                () -> manager.register("Someone Else", "AlexC", "longenough2")); // differs only by case
    }

    @Test
    void shortPasswordIsRejected() {
        assertThrows(ServiceExceptions.InvalidRegistrationException.class,
                () -> manager.register("Alex Chen", "alexc", "short"));
    }

    @Test
    void findByPassengerIdReturnsTheRegisteredPassenger() {
        var registered = manager.register("Alex Chen", "alexc", "longenough1");
        assertSame(registered, manager.findByPassengerId(registered.getPassengerId()).orElseThrow());
    }
}