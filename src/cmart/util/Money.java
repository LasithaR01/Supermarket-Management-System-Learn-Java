package cmart.util;

import java.util.Locale;

/**
 * Money helpers for till amounts. Rounds to 2 decimal places so
 * floating-point noise (e.g. 2.719999999999999) is not shown or stored.
 */
public final class Money {

    private Money() {
    }

    public static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public static String format(double value) {
        return String.format(Locale.US, "%.2f", round(value));
    }
}
