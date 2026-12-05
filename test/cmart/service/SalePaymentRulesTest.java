package cmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cmart.util.Money;
import org.junit.jupiter.api.Test;

/**
 * Baseline Sales checkout payment status / underpay detection helpers.
 * Full completeSale() needs DB + session; these guards mirror till policy.
 */
public class SalePaymentRulesTest {

    @Test
    public void unpaidWhenNothingPaid() {
        assertEquals("UnPaid", SaleService.paymentStatus(50.0, 0.0));
    }

    @Test
    public void partialWhenUnderpaid() {
        assertEquals("Partial", SaleService.paymentStatus(50.0, 44.0));
    }

    @Test
    public void paidWhenCovered() {
        assertEquals("Paid", SaleService.paymentStatus(50.0, 50.0));
        assertEquals("Paid", SaleService.paymentStatus(50.0, 60.0));
    }

    @Test
    public void underpayIsCreditCandidate() {
        double paid = Money.round(44.0);
        double bill = Money.round(50.0);
        assertTrue(paid < bill, "Paid < bill is a credit / pay-later sale");
        assertEquals("Partial", SaleService.paymentStatus(bill, paid));
    }
}
