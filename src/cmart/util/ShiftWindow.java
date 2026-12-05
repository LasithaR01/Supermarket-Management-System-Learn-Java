package cmart.util;

/**
 * Helpers for cashier-shift sales windows (opened_at → now).
 */
public final class ShiftWindow {

    private ShiftWindow() {
    }

    /**
     * True when {@code saleCreatedAt} is on/after {@code openedAt} and not after {@code closedOrNow}.
     * Timestamps are compared as strings in {@code yyyy-MM-dd HH:mm:ss} (or JDBC Timestamp toString).
     */
    public static boolean inWindow(String saleCreatedAt, String openedAt, String closedOrNow) {
        if (Validation.isBlank(saleCreatedAt) || Validation.isBlank(openedAt)) {
            return false;
        }
        String sale = normalize(saleCreatedAt);
        String open = normalize(openedAt);
        if (sale.compareTo(open) < 0) {
            return false;
        }
        if (Validation.isBlank(closedOrNow)) {
            return true;
        }
        String close = normalize(closedOrNow);
        return sale.compareTo(close) <= 0;
    }

    private static String normalize(String raw) {
        String s = raw.trim();
        if (s.length() >= 19) {
            return s.substring(0, 19).replace('T', ' ');
        }
        return s.replace('T', ' ');
    }
}
