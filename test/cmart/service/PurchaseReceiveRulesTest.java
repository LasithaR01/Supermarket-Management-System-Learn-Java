package cmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cmart.util.ReceiveMath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Partial PO receive rules used by PurchaseService.
 */
public class PurchaseReceiveRulesTest {

    @Test
    public void partialThenComplete() {
        double afterFirst = ReceiveMath.applyReceive(10, 0, 4);
        assertEquals(4.0, afterFirst, 0.001);
        assertFalse(ReceiveMath.isFullyReceived(10, afterFirst));
        double afterSecond = ReceiveMath.applyReceive(10, afterFirst, 6);
        assertEquals(10.0, afterSecond, 0.001);
        assertTrue(ReceiveMath.isFullyReceived(10, afterSecond));
    }

    @Test
    public void cannotOverReceiveOnPurchaseLine() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            public void execute() {
                ReceiveMath.applyReceive(5, 3, 3);
            }
        });
    }
}
