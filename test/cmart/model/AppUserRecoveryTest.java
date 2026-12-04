package cmart.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Per-user recovery presence flags used by AuthService forgot-password.
 */
public class AppUserRecoveryTest {

    @Test
    public void hasRecoveryCodeFalseWhenUnset() {
        AppUser user = new AppUser();
        assertFalse(user.hasRecoveryCode());
    }

    @Test
    public void hasRecoveryCodeRequiresHashAndSalt() {
        AppUser user = new AppUser();
        user.setRecoveryCodeHash("abc");
        assertFalse(user.hasRecoveryCode());
        user.setRecoveryCodeSalt("def");
        assertTrue(user.hasRecoveryCode());
    }

    @Test
    public void blankHashDoesNotCountAsConfigured() {
        AppUser user = new AppUser();
        user.setRecoveryCodeHash("   ");
        user.setRecoveryCodeSalt("salt");
        assertFalse(user.hasRecoveryCode());
    }
}
