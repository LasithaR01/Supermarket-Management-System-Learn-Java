package cmart.util;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

public class PartyValidationTest {

    @Test
    public void nameRequired() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            public void execute() {
                PartyValidation.requireName(" ", "Customer");
            }
        });
    }

    @Test
    public void phoneNeedsDigits() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            public void execute() {
                PartyValidation.requirePhone("abc", "Customer");
            }
        });
        PartyValidation.requirePhone("0771234567", "Customer");
    }
}
