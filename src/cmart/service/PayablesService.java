package cmart.service;

import cmart.dao.PurchaseDao;
import cmart.security.Permission;
import cmart.security.SessionContext;
import cmart.util.Money;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Open / unpaid purchase-order estimates for supplier payables CSV.
 */
public class PayablesService {

    private final PurchaseDao purchaseDao = new PurchaseDao();

    /**
     * Rows: PO id, supplier, status, estimated total, created.
     */
    public List<String[]> openPayablesRows() throws SQLException {
        SessionContext.require(Permission.REPORT);
        List<String[]> rows = new ArrayList<String[]>();
        List<Object[]> orders = purchaseDao.findOpenOrders();
        for (Object[] order : orders) {
            int poId = Integer.parseInt(String.valueOf(order[0]));
            double total = estimatePoTotal(poId);
            rows.add(new String[] {
                String.valueOf(order[0]),
                String.valueOf(order[2]),
                String.valueOf(order[3]),
                Money.format(total),
                String.valueOf(order[5])
            });
        }
        return rows;
    }

    public double estimatePoTotal(int poId) throws SQLException {
        List<Object[]> lines = purchaseDao.findLines(poId);
        double sum = 0;
        for (Object[] line : lines) {
            double qty;
            double cost;
            try {
                qty = Double.parseDouble(String.valueOf(line[2]));
            } catch (NumberFormatException e) {
                qty = 0;
            }
            try {
                cost = Double.parseDouble(String.valueOf(line[3]));
            } catch (NumberFormatException e) {
                cost = 0;
            }
            sum += qty * cost;
        }
        return Money.round(sum);
    }
}
