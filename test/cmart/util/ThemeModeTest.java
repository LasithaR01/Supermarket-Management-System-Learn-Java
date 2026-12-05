package cmart.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ThemeModeTest {

    @Test
    public void normalizeDefaultsToLight() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.normalize(null));
        assertEquals(ThemeMode.LIGHT, ThemeMode.normalize("weird"));
        assertEquals(ThemeMode.DARK, ThemeMode.normalize("DARK"));
    }

    @Test
    public void isDarkDetects() {
        assertTrue(ThemeMode.isDark("dark"));
        assertFalse(ThemeMode.isDark("light"));
    }
}
