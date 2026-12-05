package cmart.dao;

import cmart.db.ConnectionFactory;
import cmart.model.StockAdjustment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockAdjustDao {

    public void insert(StockAdjustment row) throws SQLException {
        String sql = "INSERT INTO stock_adjustment (barcode, product_name, qty_delta, reason, note, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, row.getBarcode());
            ps.setString(2, row.getProductName() == null ? "" : row.getProductName());
            ps.setString(3, row.getQtyDelta());
            ps.setString(4, row.getReason());
            ps.setString(5, row.getNote() == null ? "" : row.getNote());
            ps.setString(6, row.getCreatedBy() == null ? "" : row.getCreatedBy());
            ps.executeUpdate();
        } finally {
            DaoSupport.close(null, ps, con);
        }
    }

    public List<StockAdjustment> findRecent(int limit) throws SQLException {
        List<StockAdjustment> list = new ArrayList<StockAdjustment>();
        String sql = "SELECT adjust_id, barcode, product_name, qty_delta, reason, note, created_by, created_at "
                + "FROM stock_adjustment ORDER BY adjust_id DESC LIMIT ?";
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            return list;
        }
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, Math.max(1, limit));
            rs = ps.executeQuery();
            while (rs.next()) {
                StockAdjustment row = new StockAdjustment();
                row.setId(rs.getInt("adjust_id"));
                row.setBarcode(rs.getString("barcode"));
                row.setProductName(rs.getString("product_name"));
                row.setQtyDelta(rs.getString("qty_delta"));
                row.setReason(rs.getString("reason"));
                row.setNote(rs.getString("note"));
                row.setCreatedBy(rs.getString("created_by"));
                row.setCreatedAt(String.valueOf(rs.getTimestamp("created_at")));
                list.add(row);
            }
            return list;
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }

    private Connection requireConnection() throws SQLException {
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            throw new SQLException("No database connection");
        }
        return con;
    }
}
