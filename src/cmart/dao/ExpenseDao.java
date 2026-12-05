package cmart.dao;

import cmart.db.ConnectionFactory;
import cmart.model.Expense;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDao {

    public void insert(Expense expense) throws SQLException {
        String sql = "INSERT INTO expense (expense_date, category, amount, note, created_by) VALUES (?,?,?,?,?)";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, expense.getExpenseDate());
            ps.setString(2, expense.getCategory());
            ps.setString(3, expense.getAmount());
            ps.setString(4, expense.getNote() == null ? "" : expense.getNote());
            ps.setString(5, expense.getCreatedBy() == null ? "" : expense.getCreatedBy());
            ps.executeUpdate();
        } finally {
            DaoSupport.close(null, ps, con);
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM expense WHERE expense_id = ?";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } finally {
            DaoSupport.close(null, ps, con);
        }
    }

    public List<Expense> findAll() throws SQLException {
        return queryByDate(null, null);
    }

    public List<Expense> queryByDate(String fromDate, String toDate) throws SQLException {
        List<Expense> list = new ArrayList<Expense>();
        StringBuilder sql = new StringBuilder(
                "SELECT expense_id, expense_date, category, amount, note, created_by, created_at FROM expense WHERE 1=1");
        if (fromDate != null && fromDate.trim().length() > 0) {
            sql.append(" AND expense_date >= ?");
        }
        if (toDate != null && toDate.trim().length() > 0) {
            sql.append(" AND expense_date <= ?");
        }
        sql.append(" ORDER BY expense_date DESC, expense_id DESC");
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            return list;
        }
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql.toString());
            int i = 1;
            if (fromDate != null && fromDate.trim().length() > 0) {
                ps.setString(i++, fromDate.trim());
            }
            if (toDate != null && toDate.trim().length() > 0) {
                ps.setString(i++, toDate.trim());
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }

    private Expense map(ResultSet rs) throws SQLException {
        Expense e = new Expense();
        e.setId(rs.getInt("expense_id"));
        e.setExpenseDate(rs.getString("expense_date"));
        e.setCategory(rs.getString("category"));
        e.setAmount(rs.getString("amount"));
        e.setNote(rs.getString("note"));
        e.setCreatedBy(rs.getString("created_by"));
        e.setCreatedAt(String.valueOf(rs.getTimestamp("created_at")));
        return e;
    }

    private Connection requireConnection() throws SQLException {
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            throw new SQLException("No database connection");
        }
        return con;
    }
}
