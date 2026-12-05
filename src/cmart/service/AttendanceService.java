package cmart.service;

import cmart.dao.AttendanceDao;
import cmart.dao.EmployeeDao;
import cmart.model.Attendance;
import cmart.model.Employee;
import cmart.security.Permission;
import cmart.security.SessionContext;
import cmart.util.Validation;
import java.sql.SQLException;
import java.util.List;

public class AttendanceService {

    private final AttendanceDao attendanceDao = new AttendanceDao();
    private final EmployeeDao employeeDao = new EmployeeDao();

    public List<Attendance> listToday() throws SQLException {
        SessionContext.require(Permission.ATTENDANCE);
        return attendanceDao.findToday();
    }

    public void clockIn(String employeeId, String note) throws SQLException {
        SessionContext.require(Permission.ATTENDANCE);
        if (Validation.isBlank(employeeId)) {
            throw new IllegalArgumentException("Select an employee.");
        }
        Employee emp = employeeDao.findById(employeeId.trim());
        if (emp == null) {
            throw new IllegalArgumentException("Employee not found.");
        }
        Attendance open = attendanceDao.findOpenForEmployee(employeeId.trim());
        if (open != null) {
            throw new IllegalArgumentException("Already clocked in (since " + open.getClockIn() + ").");
        }
        String user = SessionContext.currentUser() == null ? "" : SessionContext.currentUser().getUsername();
        attendanceDao.clockIn(emp.getId(), emp.getName(), user, note);
    }

    public void clockOut(String employeeId) throws SQLException {
        SessionContext.require(Permission.ATTENDANCE);
        if (Validation.isBlank(employeeId)) {
            throw new IllegalArgumentException("Select an employee.");
        }
        Attendance open = attendanceDao.findOpenForEmployee(employeeId.trim());
        if (open == null) {
            throw new IllegalArgumentException("No open clock-in for this employee.");
        }
        attendanceDao.clockOut(open.getId());
    }
}
