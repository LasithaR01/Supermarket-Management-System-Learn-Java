package cmart.service;

import cmart.dao.PurchaseDao;
import cmart.model.CartItem;
import cmart.security.Permission;
import cmart.security.SessionContext;
import cmart.util.Money;
import cmart.util.ReceiveMath;
import cmart.util.Validation;
import java.sql.SQLException;
import java.util.List;

public class PurchaseService {

    private final PurchaseDao purchaseDao = new PurchaseDao();

    public int createOrder(String supplierId, String supplierName, List<CartItem> lines) throws SQLException {
        SessionContext.require(Permission.PURCHASE);
        if (Validation.isBlank(supplierName)) {
            throw new IllegalArgumentException("Supplier is required.");
        }
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Add at least one product line.");
        }
        String by = SessionContext.currentUser() == null ? "" : SessionContext.currentUser().getUsername();
        int poId = purchaseDao.insertOrder(supplierId == null ? "" : supplierId, supplierName.trim(), by);
        for (CartItem line : lines) {
            if (!Validation.isPositiveNumber(line.getQty())) {
                throw new IllegalArgumentException("Quantity must be greater than zero.");
            }
            purchaseDao.insertLine(poId, line.getBarcode(), line.getProductName(), line.getQty(),
                    line.getUnitPrice() == null ? "0" : line.getUnitPrice());
        }
        return poId;
    }

    public List<Object[]> listOpen() throws SQLException {
        SessionContext.require(Permission.PURCHASE);
        return purchaseDao.findOpenOrders();
    }

    public List<Object[]> listAll() throws SQLException {
        SessionContext.require(Permission.PURCHASE);
        return purchaseDao.findAllOrders();
    }

    public List<Object[]> listLines(int poId) throws SQLException {
        SessionContext.require(Permission.PURCHASE);
        return purchaseDao.findLines(poId);
    }

    /**
     * Receive remaining qty on all lines (full receive of what's left).
     */
    public void receive(int poId) throws SQLException {
        SessionContext.require(Permission.PURCHASE);
        List<Object[]> lines = purchaseDao.findLines(poId);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Purchase order has no lines.");
        }
        for (Object[] line : lines) {
            double ordered = parse(line[2]);
            double already = parse(line[4]);
            double left = ReceiveMath.remaining(ordered, already);
            if (left <= 0) {
                continue;
            }
            receiveLine(line, left);
        }
        closeIfComplete(poId);
    }

    /**
     * Partial receive: apply {@code qty} to the selected line (by barcode match on open PO).
     */
    public void receivePartial(int poId, String barcode, double qty) throws SQLException {
        SessionContext.require(Permission.PURCHASE);
        if (qty <= 0) {
            throw new IllegalArgumentException("Receive qty must be greater than zero.");
        }
        if (Validation.isBlank(barcode)) {
            throw new IllegalArgumentException("Barcode is required.");
        }
        List<Object[]> lines = purchaseDao.findLines(poId);
        Object[] match = null;
        for (Object[] line : lines) {
            if (barcode.equals(String.valueOf(line[0]))) {
                match = line;
                break;
            }
        }
        if (match == null) {
            throw new IllegalArgumentException("Line not found on this PO.");
        }
        receiveLine(match, qty);
        closeIfComplete(poId);
    }

    private void receiveLine(Object[] line, double incoming) throws SQLException {
        double ordered = parse(line[2]);
        double already = parse(line[4]);
        double newReceived = ReceiveMath.applyReceive(ordered, already, incoming);
        int lineId = ((Integer) line[5]).intValue();
        purchaseDao.increaseStockByBarcode(String.valueOf(line[0]), incoming);
        purchaseDao.updateLineReceived(lineId, Money.format(newReceived));
    }

    private void closeIfComplete(int poId) throws SQLException {
        List<Object[]> lines = purchaseDao.findLines(poId);
        for (Object[] line : lines) {
            if (!ReceiveMath.isFullyReceived(parse(line[2]), parse(line[4]))) {
                return;
            }
        }
        purchaseDao.markReceived(poId);
    }

    private static double parse(Object value) {
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return 0;
        }
    }
}
