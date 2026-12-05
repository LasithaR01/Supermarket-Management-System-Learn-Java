package cmart.dao;

import cmart.db.ConnectionFactory;
import cmart.model.CartItem;
import cmart.model.InvoiceFilter;
import cmart.model.Sale;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SaleDao {

    private static final String SALE_COLS =
            "saleid, INID, Cid, Customer_Name, Total_Qty, Total_Bill, Status, Balance, "
                    + "discount_amount, pay_method, tax_amount, paid_amount, cashier, created_at";

    public String peekNextInvoiceNumber() throws SQLException {
        Connection con = requireConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT val FROM extra WHERE exid = 1");
            rs = ps.executeQuery();
            int current = 0;
            if (rs.next()) {
                current = Integer.parseInt(rs.getString("val").trim());
            }
            return String.valueOf(current + 1);
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }

    public String allocateInvoiceNumber() throws SQLException {
        Connection con = requireConnection();
        PreparedStatement lockPs = null;
        PreparedStatement updPs = null;
        ResultSet rs = null;
        boolean originalAutoCommit = true;
        try {
            originalAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);

            lockPs = con.prepareStatement("SELECT val FROM extra WHERE exid = 1 FOR UPDATE");
            rs = lockPs.executeQuery();
            int current = 0;
            if (rs.next()) {
                current = Integer.parseInt(rs.getString("val").trim());
            } else {
                throw new SQLException("extra row exid=1 is missing");
            }
            int next = current + 1;

            updPs = con.prepareStatement("UPDATE extra SET val = ? WHERE exid = 1");
            updPs.setString(1, String.valueOf(next));
            if (updPs.executeUpdate() != 1) {
                throw new SQLException("Failed to update invoice counter");
            }
            con.commit();
            return String.valueOf(next);
        } catch (SQLException | NumberFormatException e) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            }
            throw new SQLException("Invalid invoice counter value", e);
        } finally {
            DaoSupport.close(rs, lockPs, null);
            try {
                if (updPs != null) {
                    updPs.close();
                }
            } catch (SQLException ignored) {
            }
            try {
                con.setAutoCommit(originalAutoCommit);
            } catch (SQLException ignored) {
            }
            DaoSupport.close(null, null, con);
        }
    }

    public void insertCartItem(CartItem item) throws SQLException {
        String sql = "INSERT INTO cart (INID, Product_Name, Bar_code, qty, Unit_Price, Total_Price, "
                + "line_discount, unit_cost) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, item.getInvoiceId());
            ps.setString(2, item.getProductName());
            ps.setString(3, item.getBarcode());
            ps.setString(4, item.getQty());
            ps.setString(5, item.getUnitPrice());
            ps.setString(6, item.getTotalPrice());
            ps.setString(7, item.getLineDiscount() == null || item.getLineDiscount().trim().isEmpty()
                    ? "0" : item.getLineDiscount());
            ps.setString(8, item.getUnitCost() == null || item.getUnitCost().trim().isEmpty()
                    ? "0" : item.getUnitCost());
            ps.executeUpdate();
        } finally {
            DaoSupport.close(null, ps, con);
        }
    }

    public void insertSale(Sale sale) throws SQLException {
        String sql = "INSERT INTO sales (INID, Cid, Customer_Name, Total_Qty, Total_Bill, Status, Balance, "
                + "discount_amount, pay_method, tax_amount, paid_amount, cashier) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, sale.getInvoiceId());
            ps.setString(2, sale.getCustomerId());
            ps.setString(3, sale.getCustomerName());
            ps.setString(4, sale.getTotalQty());
            ps.setString(5, sale.getTotalBill());
            ps.setString(6, sale.getStatus());
            ps.setString(7, sale.getBalance());
            ps.setString(8, sale.getDiscountAmount() == null ? "0" : sale.getDiscountAmount());
            ps.setString(9, sale.getPayMethod() == null ? "CASH" : sale.getPayMethod());
            ps.setString(10, sale.getTaxAmount() == null ? "0" : sale.getTaxAmount());
            ps.setString(11, sale.getPaidAmount() == null ? "0" : sale.getPaidAmount());
            ps.setString(12, sale.getCashier() == null ? "" : sale.getCashier());
            ps.executeUpdate();
        } finally {
            DaoSupport.close(null, ps, con);
        }
    }

    public Sale findByInvoiceId(String invoiceId) throws SQLException {
        String sql = "SELECT " + SALE_COLS + " FROM sales WHERE INID = ?";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, invoiceId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapSale(rs);
            }
            return null;
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }

    public void updateSettlement(String invoiceId, String status, String balance, String paidAmount)
            throws SQLException {
        String sql = "UPDATE sales SET Status = ?, Balance = ?, paid_amount = ? WHERE INID = ?";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, balance);
            ps.setString(3, paidAmount);
            ps.setString(4, invoiceId);
            ps.executeUpdate();
        } finally {
            DaoSupport.close(null, ps, con);
        }
    }

    public List<Sale> findAll() throws SQLException {
        String sql = "SELECT " + SALE_COLS + " FROM sales ORDER BY saleid DESC";
        return queryList(sql, null, null);
    }

    public List<Sale> findByFilter(InvoiceFilter filter) throws SQLException {
        String sql = "SELECT " + SALE_COLS + " FROM sales WHERE CAST(INID AS CHAR) LIKE ? "
                + "AND Customer_Name LIKE ? AND Status LIKE ? ORDER BY saleid DESC";
        List<Sale> list = new ArrayList<Sale>();
        Connection con = requireConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            InvoiceFilter f = filter == null ? new InvoiceFilter() : filter;
            ps = con.prepareStatement(sql);
            ps.setString(1, "%" + f.getInvoiceId() + "%");
            ps.setString(2, "%" + f.getCustomerName() + "%");
            ps.setString(3, "%" + f.getStatus() + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapSale(rs));
            }
            return list;
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }

    public List<Sale> findByCreatedDateRange(String fromDate, String toDate) throws SQLException {
        String sql = "SELECT " + SALE_COLS + " FROM sales WHERE DATE(created_at) >= ? AND DATE(created_at) <= ? "
                + "ORDER BY saleid DESC";
        List<Sale> list = new ArrayList<Sale>();
        Connection con = requireConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, fromDate);
            ps.setString(2, toDate);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapSale(rs));
            }
            return list;
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }

    public List<CartItem> findCartByInvoice(String invoiceId) throws SQLException {
        List<CartItem> list = new ArrayList<CartItem>();
        String sql = "SELECT INID, Product_Name, Bar_code, qty, Unit_Price, Total_Price, line_discount, unit_cost "
                + "FROM cart WHERE INID = ?";
        Connection con = requireConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, invoiceId);
            rs = ps.executeQuery();
            while (rs.next()) {
                CartItem item = new CartItem();
                item.setInvoiceId(rs.getString("INID"));
                item.setProductName(rs.getString("Product_Name"));
                item.setBarcode(rs.getString("Bar_code"));
                item.setQty(rs.getString("qty"));
                item.setUnitPrice(rs.getString("Unit_Price"));
                item.setTotalPrice(rs.getString("Total_Price"));
                try {
                    item.setLineDiscount(rs.getString("line_discount"));
                } catch (SQLException e) {
                    item.setLineDiscount("0");
                }
                try {
                    item.setUnitCost(rs.getString("unit_cost"));
                } catch (SQLException e) {
                    item.setUnitCost("0");
                }
                list.add(item);
            }
            return list;
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }

    private List<Sale> queryList(String sql, String a, String b) throws SQLException {
        List<Sale> list = new ArrayList<Sale>();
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
                list.add(mapSale(rs));
            }
            return list;
        } finally {
            DaoSupport.close(rs, ps, con);
        }
    }

    private Sale mapSale(ResultSet rs) throws SQLException {
        Sale sale = new Sale();
        sale.setSaleId(rs.getString("saleid"));
        sale.setInvoiceId(rs.getString("INID"));
        sale.setCustomerId(rs.getString("Cid"));
        sale.setCustomerName(rs.getString("Customer_Name"));
        sale.setTotalQty(rs.getString("Total_Qty"));
        sale.setTotalBill(rs.getString("Total_Bill"));
        sale.setStatus(rs.getString("Status"));
        sale.setBalance(rs.getString("Balance"));
        try {
            sale.setDiscountAmount(rs.getString("discount_amount"));
        } catch (SQLException e) {
            sale.setDiscountAmount("0");
        }
        try {
            sale.setPayMethod(rs.getString("pay_method"));
        } catch (SQLException e) {
            sale.setPayMethod("CASH");
        }
        try {
            sale.setTaxAmount(rs.getString("tax_amount"));
        } catch (SQLException e) {
            sale.setTaxAmount("0");
        }
        try {
            sale.setPaidAmount(rs.getString("paid_amount"));
        } catch (SQLException e) {
            sale.setPaidAmount("0");
        }
        try {
            sale.setCashier(rs.getString("cashier"));
        } catch (SQLException e) {
            sale.setCashier("");
        }
        try {
            sale.setCreatedAt(String.valueOf(rs.getTimestamp("created_at")));
        } catch (SQLException e) {
            sale.setCreatedAt("");
        }
        return sale;
    }

    private Connection requireConnection() throws SQLException {
        Connection con = ConnectionFactory.getConnection();
        if (con == null) {
            throw new SQLException("No database connection");
        }
        return con;
    }
}
