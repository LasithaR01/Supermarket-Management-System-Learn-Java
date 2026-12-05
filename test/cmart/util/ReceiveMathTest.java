package cmart.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ReceiveMathTest {

    @Test
    public void remainingNeverNegative() {
        assertEquals(7.0, ReceiveMath.remaining(10, 3), 0.001);
        assertEquals(0.0, ReceiveMath.remaining(5, 8), 0.001);
    }

    @Test
    public void applyReceiveAccumulates() {
        assertEquals(6.0, ReceiveMath.applyReceive(10, 2, 4), 0.001);
    }

    @Test
    public void applyReceiveRejectsOver() {
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            public void execute() {
                ReceiveMath.applyReceive(10, 8, 5);
            }
        });
    }

    @Test
    public void fullyReceivedWhenComplete() {
        assertTrue(ReceiveMath.isFullyReceived(10, 10));
        assertFalse(ReceiveMath.isFullyReceived(10, 9));
    }
}
