package cmart.model;

public class Attendance {

    private int id;
    private String employeeId;
    private String employeeName;
    private String username;
    private String clockIn;
    private String clockOut;
    private String note;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getClockIn() { return clockIn; }
    public void setClockIn(String clockIn) { this.clockIn = clockIn; }
    public String getClockOut() { return clockOut; }
    public void setClockOut(String clockOut) { this.clockOut = clockOut; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
