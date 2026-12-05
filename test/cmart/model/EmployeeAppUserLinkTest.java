package cmart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/**
 * Wave 3 employee ↔ app_user optional link.
 */
public class EmployeeAppUserLinkTest {

    @Test
    public void appUserIdRoundTrip() {
        Employee emp = new Employee();
        assertNull(emp.getAppUserId());
        emp.setAppUserId(Integer.valueOf(7));
        assertEquals(Integer.valueOf(7), emp.getAppUserId());
        emp.setAppUserId(null);
        assertNull(emp.getAppUserId());
    }

    @Test
    public void nameAndPhoneHold() {
        Employee emp = new Employee();
        emp.setName("Kasun");
        emp.setPhone("0771234567");
        assertEquals("Kasun", emp.getName());
        assertEquals("0771234567", emp.getPhone());
    }
}
