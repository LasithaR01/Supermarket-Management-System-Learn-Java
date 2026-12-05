package cmart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class ProductCategoryFieldsTest {

    @Test
    public void categoryCostExpiryRoundTrip() {
        Product p = new Product();
        p.setCategory("Dairy");
        p.setCostPrice("12.50");
        p.setExpiryDate("2026-12-31");
        assertEquals("Dairy", p.getCategory());
        assertEquals("12.50", p.getCostPrice());
        assertEquals("2026-12-31", p.getExpiryDate());
    }

    @Test
    public void packSizeAndTaxableDefaults() {
        Product p = new Product();
        p.setPackSize("12");
        p.setTaxable(false);
        assertEquals("12", p.getPackSize());
        assertEquals(false, p.isTaxable());
    }
}
