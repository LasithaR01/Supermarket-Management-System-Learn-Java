package cmart.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class PackMathTest {

    @Test
    public void packSizeDefaultsToOne() {
        assertEquals(1.0, PackMath.packSizeOrOne(null), 0.001);
        assertEquals(1.0, PackMath.packSizeOrOne(""), 0.001);
        assertEquals(1.0, PackMath.packSizeOrOne("0"), 0.001);
        assertEquals(12.0, PackMath.packSizeOrOne("12"), 0.001);
    }

    @Test
    public void piecesFromPacksExpands() {
        assertEquals(24.0, PackMath.piecesFromPacks(2, "12"), 0.001);
        assertEquals(3.0, PackMath.piecesFromPacks(3, null), 0.001);
    }

    @Test
    public void marginPercentUsesPriceBase() {
        assertEquals(50.0, PackMath.marginPercent(100, 50), 0.001);
        assertEquals(0.0, PackMath.marginPercent(0, 10), 0.001);
    }
}
