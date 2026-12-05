package cmart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class SupplierFieldsTest {

    @Test
    public void supplierCoreFieldsRoundTrip() {
        Supplier s = new Supplier();
        s.setId("1");
        s.setName("Fresh Farms");
        s.setPhone("0112345678");
        s.setCity("Colombo");
        assertEquals("1", s.getId());
        assertEquals("Fresh Farms", s.getName());
        assertEquals("0112345678", s.getPhone());
        assertEquals("Colombo", s.getCity());
    }
}
