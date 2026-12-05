package cmart.util;

/**
 * Convert pack quantities to piece quantities for till / stock.
 */
public final class PackMath {

    private PackMath() {
    }

    public static double packSizeOrOne(String packSize) {
        if (packSize == null || packSize.trim().isEmpty()) {
            return 1.0;
        }
        try {
            double value = Double.parseDouble(packSize.trim());
            return value <= 0 ? 1.0 : value;
        } catch (NumberFormatException e) {
            return 1.0;
        }
    }

    public static double piecesFromPacks(double packs, String packSize) {
        return Money.round(packs * packSizeOrOne(packSize));
    }

    public static double marginPercent(double price, double cost) {
        if (price <= 0) {
            return 0;
        }
        return Money.round(((price - cost) / price) * 100.0);
    }
}
