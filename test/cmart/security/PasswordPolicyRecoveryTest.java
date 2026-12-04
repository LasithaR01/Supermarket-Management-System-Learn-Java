package cmart.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Recovery-code policy used by Settings save and AuthService reset.
 */
public class PasswordPolicyRecoveryTest {

    @Test
    public void acceptsCodeWithDigitAndMinLength() {
        assertDoesNotThrow(new org.junit.jupiter.api.function.Executable() {
            public void execute() {
                PasswordPolicy.validateRecoveryCode("shop99".toCharArray());
            }
        });
    }

    @Test
    public void rejectsShortRecoveryCode() {
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            public void execute() {
                PasswordPolicy.validateRecoveryCode("ab1".toCharArray());
            }
        });
    }

    @Test
    public void rejectsCodeWithoutDigit() {
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            public void execute() {
                PasswordPolicy.validateRecoveryCode("abcdef".toCharArray());
            }
        });
    }
}
