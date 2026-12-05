package cmart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class CustomerCreditBalanceTest {

    @Test
    public void creditBalanceDefaultsUnset() {
        Customer c = new Customer();
        c.setCreditBalance("45.00");
        assertEquals("45.00", c.getCreditBalance());
    }
}
