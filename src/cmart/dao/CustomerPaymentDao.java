package cmart.dao;

import cmart.db.ConnectionFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerPaymentDao {

    public void insert(String customerId, String invoiceId, String amount, String payMethod,
            String note, String createdBy) throws SQLException {
        String sql = "INSERT INTO customer_payment (customer_id, invoice_id, amount, pay_method, note, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            throw new SQLException("No database connection");
        }
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, customerId == null ? "" : customerId);
            ps.setString(2, invoiceId == null ? "" : invoiceId);
            ps.setString(3, amount);
            ps.setString(4, payMethod == null ? "CASH" : payMethod);
            ps.setString(5, note == null ? "" : note);
            ps.setString(6, createdBy == null ? "" : createdBy);
            ps.executeUpdate();
        } finally {
            DaoSupport.close(null, ps, con);
        }
    }

    /**
     * Rows: amount, pay_method, note, created_by, created_at
     */
    public List<Object[]> findByInvoice(String invoiceId) throws SQLException {
        List<Object[]> list = new ArrayList<Object[]>();
        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            return list;
        }
        String sql = "SELECT amount, pay_method, note, created_by, created_at FROM customer_payment "
                + "WHERE invoice_id = ? ORDER BY payment_id DESC";
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            return list;
        }
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, invoiceId.trim());
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[] {
                    rs.getString(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    String.valueOf(rs.getTimestamp(5))
                });
            }
            return list;
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }
}
