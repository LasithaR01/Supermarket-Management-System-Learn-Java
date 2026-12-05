package cmart.dao;

import cmart.db.ConnectionFactory;
import cmart.model.Attendance;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDao {

    public void clockIn(String employeeId, String employeeName, String username, String note)
            throws SQLException {
        String sql = "INSERT INTO attendance (employee_id, employee_name, username, note) VALUES (?,?,?,?)";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, employeeId);
            ps.setString(2, employeeName == null ? "" : employeeName);
            ps.setString(3, username == null ? "" : username);
            ps.setString(4, note == null ? "" : note);
            ps.executeUpdate();
        } finally {
            DaoSupport.close(null, ps, con);
        }
    }

    public void clockOut(int attendanceId) throws SQLException {
        String sql = "UPDATE attendance SET clock_out = CURRENT_TIMESTAMP WHERE attendance_id = ? AND clock_out IS NULL";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, attendanceId);
            ps.executeUpdate();
        } finally {
            DaoSupport.close(null, ps, con);
        }
    }

    public Attendance findOpenForEmployee(String employeeId) throws SQLException {
        String sql = "SELECT attendance_id, employee_id, employee_name, username, clock_in, clock_out, note "
                + "FROM attendance WHERE employee_id = ? AND clock_out IS NULL ORDER BY attendance_id DESC LIMIT 1";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, employeeId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
            return null;
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }

    public List<Attendance> findToday() throws SQLException {
        String sql = "SELECT attendance_id, employee_id, employee_name, username, clock_in, clock_out, note "
                + "FROM attendance WHERE DATE(clock_in) = CURDATE() ORDER BY attendance_id DESC";
        List<Attendance> list = new ArrayList<Attendance>();
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            return list;
        }
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }

    private Attendance map(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setId(rs.getInt("attendance_id"));
        a.setEmployeeId(rs.getString("employee_id"));
        a.setEmployeeName(rs.getString("employee_name"));
        a.setUsername(rs.getString("username"));
        a.setClockIn(String.valueOf(rs.getTimestamp("clock_in")));
        if (rs.getTimestamp("clock_out") != null) {
            a.setClockOut(String.valueOf(rs.getTimestamp("clock_out")));
        } else {
            a.setClockOut("");
        }
        a.setNote(rs.getString("note"));
        return a;
    }

    private Connection requireConnection() throws SQLException {
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            throw new SQLException("No database connection");
        }
        return con;
    }
}
