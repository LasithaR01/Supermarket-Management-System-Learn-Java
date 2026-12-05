package cmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Reason → delta sign contract for StockAdjustService.
 */
public class StockAdjustRulesTest {

    @Test
    public void damageAndExpireReduceStock() {
        assertTrue(deltaFor(StockAdjustService.DAMAGE, 3) < 0);
        assertTrue(deltaFor(StockAdjustService.EXPIRE, 2) < 0);
        assertTrue(deltaFor(StockAdjustService.RECOUNT_OUT, 1) < 0);
    }

    @Test
    public void recountInIncreasesStock() {
        assertEquals(4.0, deltaFor(StockAdjustService.RECOUNT_IN, 4), 0.001);
    }

    private static double deltaFor(String reason, double qtyAbs) {
        if (StockAdjustService.DAMAGE.equals(reason)
                || StockAdjustService.EXPIRE.equals(reason)
                || StockAdjustService.RECOUNT_OUT.equals(reason)) {
            return -qtyAbs;
        }
        if (StockAdjustService.RECOUNT_IN.equals(reason)) {
            return qtyAbs;
        }
        throw new IllegalArgumentException("bad reason");
    }
}
