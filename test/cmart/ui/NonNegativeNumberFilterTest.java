package cmart.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Baseline Sales qty rules — minus sign blocked; letters left for Add-to-cart alert.
 */
public class NonNegativeNumberFilterTest {

    @Test
    public void rejectsMinusSign() {
        assertFalse(NonNegativeNumberFilter.allowed("-3"));
        assertFalse(NonNegativeNumberFilter.allowed("12-"));
    }

    @Test
    public void allowsDigitsAndLetters() {
        assertTrue(NonNegativeNumberFilter.allowed("3"));
        assertTrue(NonNegativeNumberFilter.allowed("2.5"));
        assertTrue(NonNegativeNumberFilter.allowed("abc"));
    }

    @Test
    public void nonNegativeNumberHelper() {
        assertTrue(NonNegativeNumberFilter.isNonNegativeNumber("0"));
        assertTrue(NonNegativeNumberFilter.isNonNegativeNumber("12.5"));
        assertFalse(NonNegativeNumberFilter.isNonNegativeNumber("abc"));
        assertFalse(NonNegativeNumberFilter.isNonNegativeNumber("-1"));
    }
}
