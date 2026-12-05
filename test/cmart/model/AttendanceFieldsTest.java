package cmart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Baseline coverage for Attendance module (QA Agent name hint: Attendance).
 */
public class AttendanceFieldsTest {

    @Test
    public void attendanceRoundTrip() {
        Attendance a = new Attendance();
        a.setId(3);
        a.setEmployeeId("E1");
        a.setEmployeeName("Nimal");
        a.setUsername("cashier1");
        a.setClockIn("2026-03-01 09:00:00");
        a.setClockOut("2026-03-01 17:00:00");
        a.setNote("morning");
        assertEquals(3, a.getId());
        assertEquals("E1", a.getEmployeeId());
        assertEquals("Nimal", a.getEmployeeName());
        assertEquals("cashier1", a.getUsername());
        assertEquals("2026-03-01 09:00:00", a.getClockIn());
        assertEquals("2026-03-01 17:00:00", a.getClockOut());
        assertEquals("morning", a.getNote());
    }
}
