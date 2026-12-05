package cmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cmart.util.CreditRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Invoice collect-payment rules (shared with InvoiceService).
 */
public class InvoicePaymentRulesTest {

    @Test
    public void collectPartialLeavesDue() {
        assertEquals(30.0, CreditRules.dueRemaining(50, 20), 0.001);
        assertEquals("Partial", CreditRules.paymentStatus(50, 20));
    }

    @Test
    public void collectExactClearsToPaid() {
        assertEquals(0.0, CreditRules.dueRemaining(40, 40), 0.001);
        assertEquals("Paid", CreditRules.paymentStatus(40, 40));
    }

    @Test
    public void collectCannotExceedInvoiceDue() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            public void execute() {
                CreditRules.dueRemaining(10, 15);
            }
        });
    }
}
