package cmart.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Baseline Sales money rules — floating-point noise must never reach the DB.
 */
public class MoneyTest {

    @Test
    public void changeFromBillRoundsToTwoDecimals() {
        double raw = 20.0 - 17.28;
        assertEquals("2.72", Money.format(raw));
        assertTrue(Money.format(raw).length() <= 10);
    }

    @Test
    public void roundMatchesCurrencyCents() {
        assertEquals(2.72, Money.round(20.0 - 17.28), 0.0000001);
        assertEquals(17.28, Money.round(18.0 * 0.96), 0.0000001);
    }

    @Test
    public void formatAlwaysTwoPlaces() {
        assertEquals("50.00", Money.format(50));
        assertEquals("0.00", Money.format(0));
    }
}
