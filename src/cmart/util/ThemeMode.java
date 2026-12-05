package cmart.util;

/**
 * Parse persisted {@code ui.theme} values.
 */
public final class ThemeMode {

    public static final String LIGHT = "light";
    public static final String DARK = "dark";

    private ThemeMode() {
    }

    public static String normalize(String raw) {
        if (raw != null && DARK.equalsIgnoreCase(raw.trim())) {
            return DARK;
        }
        return LIGHT;
    }

    public static boolean isDark(String raw) {
        return DARK.equals(normalize(raw));
    }
}
