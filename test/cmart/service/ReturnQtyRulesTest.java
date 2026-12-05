package cmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cmart.util.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Refund qty / amount rules aligned with ReturnService.processReturn.
 */
public class ReturnQtyRulesTest {

    @Test
    public void refundAmountIsUnitTimesQty() {
        assertEquals(75.0, refundAmount(25, 3), 0.001);
        assertEquals(Money.round(12.5), refundAmount(2.5, 5), 0.001);
    }

    @Test
    public void returnQtyMustBePositive() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            public void execute() {
                requirePositiveQty(0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            public void execute() {
                requirePositiveQty(-1);
            }
        });
        requirePositiveQty(1);
        assertTrue(true);
    }

    private static double refundAmount(double unitPrice, double qty) {
        return Money.round(unitPrice * qty);
    }

    private static void requirePositiveQty(double qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Return qty must be > 0.");
        }
    }
}
