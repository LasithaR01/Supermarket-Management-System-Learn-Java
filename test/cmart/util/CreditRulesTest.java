package cmart.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class CreditRulesTest {

    @Test
    public void unpaidWhenNothingPaid() {
        assertEquals("UnPaid", CreditRules.paymentStatus(50, 0));
    }

    @Test
    public void partialWhenUnderpaid() {
        assertEquals("Partial", CreditRules.paymentStatus(50, 20));
    }

    @Test
    public void paidWhenCovered() {
        assertEquals("Paid", CreditRules.paymentStatus(50, 50));
        assertEquals("Paid", CreditRules.paymentStatus(50, 60));
    }

    @Test
    public void balanceIsDueWhenUnderpaid() {
        assertEquals(30.0, CreditRules.balanceForSale(50, 20), 0.001);
    }

    @Test
    public void balanceIsChangeWhenOverpaid() {
        assertEquals(10.0, CreditRules.balanceForSale(50, 60), 0.001);
    }

    @Test
    public void creditSaleDetected() {
        assertTrue(CreditRules.isCreditSale(100, 40));
        assertFalse(CreditRules.isCreditSale(100, 100));
    }

    @Test
    public void collectCannotExceedDue() {
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            public void execute() {
                CreditRules.dueRemaining(20, 25);
            }
        });
    }

    @Test
    public void collectReducesDue() {
        assertEquals(5.0, CreditRules.dueRemaining(20, 15), 0.001);
    }
}
