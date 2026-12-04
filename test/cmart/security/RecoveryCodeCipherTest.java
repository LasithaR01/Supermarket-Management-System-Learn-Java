package cmart.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Viewable recovery-code encryption (Settings "View code") — separate from PBKDF2 verify.
 */
public class RecoveryCodeCipherTest {

    @Test
    public void encryptDecryptRoundTrip() {
        char[] code = "ownerSafe1".toCharArray();
        String packed = RecoveryCodeCipher.encrypt(code);
        assertEquals("ownerSafe1", RecoveryCodeCipher.decrypt(packed));
    }

    @Test
    public void encryptProducesDifferentCiphertextEachTime() {
        char[] code = "ownerSafe1".toCharArray();
        String a = RecoveryCodeCipher.encrypt(code);
        String b = RecoveryCodeCipher.encrypt(code);
        assertNotEquals(a, b);
        assertEquals(RecoveryCodeCipher.decrypt(a), RecoveryCodeCipher.decrypt(b));
    }

    @Test
    public void decryptBlankReturnsNull() {
        assertNull(RecoveryCodeCipher.decrypt(""));
        assertNull(RecoveryCodeCipher.decrypt(null));
    }

    @Test
    public void encryptRejectsEmpty() {
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            public void execute() {
                RecoveryCodeCipher.encrypt(new char[0]);
            }
        });
    }
}
