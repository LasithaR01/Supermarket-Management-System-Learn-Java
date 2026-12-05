package cmart.service;

import cmart.dao.ProductDao;
import cmart.dao.StockAdjustDao;
import cmart.model.Product;
import cmart.model.StockAdjustment;
import cmart.security.Permission;
import cmart.security.SessionContext;
import cmart.util.Validation;
import java.sql.SQLException;
import java.util.List;

public class StockAdjustService {

    public static final String DAMAGE = "DAMAGE";
    public static final String EXPIRE = "EXPIRE";
    public static final String RECOUNT_IN = "RECOUNT_IN";
    public static final String RECOUNT_OUT = "RECOUNT_OUT";

    private final ProductDao productDao = new ProductDao();
    private final StockAdjustDao adjustDao = new StockAdjustDao();

    public List<StockAdjustment> recent(int limit) throws SQLException {
        SessionContext.require(Permission.STOCK_ADJUST);
        return adjustDao.findRecent(limit);
    }

    public void adjust(String barcode, double qtyAbs, String reason, String note) throws SQLException {
        SessionContext.require(Permission.STOCK_ADJUST);
        if (Validation.isBlank(barcode)) {
            throw new IllegalArgumentException("Barcode is required.");
        }
        if (qtyAbs <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        String r = reason == null ? "" : reason.trim().toUpperCase();
        double delta;
        if (DAMAGE.equals(r) || EXPIRE.equals(r) || RECOUNT_OUT.equals(r)) {
            delta = -qtyAbs;
        } else if (RECOUNT_IN.equals(r)) {
            delta = qtyAbs;
        } else {
            throw new IllegalArgumentException("Reason must be DAMAGE, EXPIRE, RECOUNT_IN, or RECOUNT_OUT.");
        }
        Product product = productDao.findByBarcode(barcode.trim());
        if (product == null) {
            throw new IllegalArgumentException("Product not found for barcode.");
        }
        boolean ok = productDao.adjustStockByBarcode(barcode.trim(), delta);
        if (!ok) {
            throw new IllegalArgumentException("Stock adjust failed (not enough qty or missing product).");
        }
        StockAdjustment row = new StockAdjustment();
        row.setBarcode(barcode.trim());
        row.setProductName(product.getName());
        row.setQtyDelta(String.valueOf(delta));
        row.setReason(r);
        row.setNote(note == null ? "" : note.trim());
        row.setCreatedBy(SessionContext.currentUser() == null ? "" : SessionContext.currentUser().getUsername());
        adjustDao.insert(row);
        new AuditService().record(AuditService.STOCK_ADJUST, row.getCreatedBy(),
                r + " " + delta + " for " + barcode.trim());
    }
}
