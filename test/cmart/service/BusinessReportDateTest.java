package cmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class BusinessReportDateTest {

    @Test
    public void todayIsIsoDate() {
        String today = BusinessReportService.today();
        assertEquals(10, today.length());
        assertTrue(today.charAt(4) == '-' && today.charAt(7) == '-');
    }

    @Test
    public void daysAgoIsBeforeOrEqualToday() {
        String ago = BusinessReportService.daysAgo(7);
        String today = BusinessReportService.today();
        assertTrue(ago.compareTo(today) <= 0);
    }
}
