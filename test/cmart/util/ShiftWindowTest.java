package cmart.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ShiftWindowTest {

    @Test
    public void includesSalesAfterOpen() {
        assertTrue(ShiftWindow.inWindow(
                "2026-03-01 10:00:00",
                "2026-03-01 09:00:00",
                "2026-03-01 18:00:00"));
    }

    @Test
    public void excludesSalesBeforeOpen() {
        assertFalse(ShiftWindow.inWindow(
                "2026-03-01 08:00:00",
                "2026-03-01 09:00:00",
                "2026-03-01 18:00:00"));
    }

    @Test
    public void openEndedWindowUsesNowBlankClose() {
        assertTrue(ShiftWindow.inWindow(
                "2026-03-01 10:00:00",
                "2026-03-01 09:00:00",
                null));
    }
}
