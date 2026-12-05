package cmart.dao;

import cmart.db.ConnectionFactory;
import cmart.model.Product;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    private static final String COLS =
            "pid, Product_Name, Bar_code, Price, Qty, Sid, category, cost_price, expiry_date, pack_size, taxable";

    public List<Product> findAll() throws SQLException {
        return query("SELECT " + COLS + " FROM product ORDER BY Product_Name");
    }

    public Product findById(String id) throws SQLException {
        return queryOne("SELECT " + COLS + " FROM product WHERE pid = ?", id);
    }

    public Product findByName(String name) throws SQLException {
        return queryOne("SELECT " + COLS + " FROM product WHERE Product_Name = ?", name);
    }

    public Product findByBarcode(String barcode) throws SQLException {
        return queryOne("SELECT " + COLS + " FROM product WHERE Bar_code = ?", barcode);
    }

    public boolean deductStockByBarcode(String barcode, double qty) throws SQLException {
        if (barcode == null || barcode.trim().isEmpty() || qty <= 0) {
            return false;
        }
        String sql = "UPDATE product SET Qty = CAST(CAST(Qty AS DECIMAL(12,2)) - ? AS CHAR) "
                + "WHERE Bar_code = ? AND CAST(Qty AS DECIMAL(12,2)) >= ?";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setDouble(1, qty);
            ps.setString(2, barcode);
            ps.setDouble(3, qty);
            return ps.executeUpdate() == 1;
        } finally {
            close(null, ps, con);
        }
    }

    public boolean adjustStockByBarcode(String barcode, double delta) throws SQLException {
        if (barcode == null || barcode.trim().isEmpty() || delta == 0) {
            return false;
        }
        if (delta < 0) {
            return deductStockByBarcode(barcode, -delta);
        }
        String sql = "UPDATE product SET Qty = CAST(CAST(Qty AS DECIMAL(12,2)) + ? AS CHAR) WHERE Bar_code = ?";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setDouble(1, delta);
            ps.setString(2, barcode);
            return ps.executeUpdate() == 1;
        } finally {
            close(null, ps, con);
        }
    }

    public List<Product> findLowStock(double threshold) throws SQLException {
        List<Product> list = new ArrayList<Product>();
        String sql = "SELECT " + COLS + " FROM product "
                + "WHERE CAST(Qty AS DECIMAL(12,2)) <= ? ORDER BY CAST(Qty AS DECIMAL(12,2)) ASC";
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            return list;
        }
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setDouble(1, threshold);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } finally {
            close(rs, ps, con);
        }
    }

    public List<Product> findExpiringOnOrBefore(String yyyyMmDd) throws SQLException {
        List<Product> list = new ArrayList<Product>();
        String sql = "SELECT " + COLS + " FROM product "
                + "WHERE expiry_date IS NOT NULL AND expiry_date <> '' AND expiry_date <= ? "
                + "ORDER BY expiry_date ASC";
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            return list;
        }
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, yyyyMmDd == null ? "" : yyyyMmDd);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } finally {
            close(rs, ps, con);
        }
    }

    public List<Product> findByCategory(String category) throws SQLException {
        List<Product> list = new ArrayList<Product>();
        String sql = "SELECT " + COLS + " FROM product WHERE category LIKE ? ORDER BY Product_Name";
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            return list;
        }
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, "%" + (category == null ? "" : category.trim()) + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } finally {
            close(rs, ps, con);
        }
    }

    public List<Product> findByNameLike(String name) throws SQLException {
        List<Product> list = new ArrayList<Product>();
        String sql = "SELECT " + COLS + " FROM product WHERE Product_Name LIKE ?";
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            return list;
        }
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, "%" + name + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } finally {
            close(rs, ps, con);
        }
        return list;
    }

    public void insert(Product product) throws SQLException {
        String sql = "INSERT INTO product (Product_Name, Bar_code, Price, Qty, Sid, category, cost_price, expiry_date, "
                + "pack_size, taxable) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            bindProduct(ps, product);
            ps.executeUpdate();
        } finally {
            close(null, ps, con);
        }
    }

    public void update(Product product) throws SQLException {
        String sql = "UPDATE product SET Product_Name=?, Bar_code=?, Price=?, Qty=?, Sid=?, "
                + "category=?, cost_price=?, expiry_date=?, pack_size=?, taxable=? WHERE pid=?";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            bindProduct(ps, product);
            ps.setString(11, product.getId());
            ps.executeUpdate();
        } finally {
            close(null, ps, con);
        }
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM product WHERE pid = ?";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, id);
            ps.executeUpdate();
        } finally {
            close(null, ps, con);
        }
    }

    private void bindProduct(PreparedStatement ps, Product product) throws SQLException {
        ps.setString(1, product.getName());
        ps.setString(2, product.getBarcode());
        ps.setString(3, product.getPrice());
        ps.setString(4, product.getQty());
        ps.setString(5, product.getSupplierId());
        ps.setString(6, product.getCategory() == null ? "" : product.getCategory());
        ps.setString(7, product.getCostPrice() == null || product.getCostPrice().trim().isEmpty()
                ? "0" : product.getCostPrice());
        ps.setString(8, product.getExpiryDate() == null ? "" : product.getExpiryDate());
        String pack = product.getPackSize();
        if (pack == null || pack.trim().isEmpty()) {
            pack = "1";
        }
        ps.setString(9, pack);
        ps.setInt(10, product.isTaxable() ? 1 : 0);
    }

    private List<Product> query(String sql) throws SQLException {
        List<Product> list = new ArrayList<Product>();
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
            close(rs, ps, con);
        }
    }

    private Product queryOne(String sql, String arg) throws SQLException {
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            return null;
        }
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, arg);
            rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
            return null;
        } finally {
            close(rs, ps, con);
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getString("pid"));
        p.setName(rs.getString("Product_Name"));
        p.setBarcode(rs.getString("Bar_code"));
        p.setPrice(rs.getString("Price"));
        p.setQty(rs.getString("Qty"));
        p.setSupplierId(rs.getString("Sid"));
        try {
            p.setCategory(rs.getString("category"));
        } catch (SQLException e) {
            p.setCategory("");
        }
        try {
            p.setCostPrice(rs.getString("cost_price"));
        } catch (SQLException e) {
            p.setCostPrice("0");
        }
        try {
            p.setExpiryDate(rs.getString("expiry_date"));
        } catch (SQLException e) {
            p.setExpiryDate("");
        }
        try {
            String pack = rs.getString("pack_size");
            p.setPackSize(pack == null || pack.trim().isEmpty() ? "1" : pack);
        } catch (SQLException e) {
            p.setPackSize("1");
        }
        try {
            p.setTaxable(rs.getInt("taxable") != 0);
        } catch (SQLException e) {
            p.setTaxable(true);
        }
        return p;
    }

    private Connection requireConnection() throws SQLException {
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            throw new SQLException("No database connection");
        }
        return con;
    }

    private void close(ResultSet rs, PreparedStatement ps, Connection con) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
        try { if (con != null) con.close(); } catch (SQLException ignored) {}
    }
}
