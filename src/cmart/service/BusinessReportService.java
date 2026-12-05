package cmart.service;

import cmart.dao.ExpenseDao;
import cmart.dao.SaleDao;
import cmart.model.CartItem;
import cmart.model.Expense;
import cmart.model.Sale;
import cmart.security.Permission;
import cmart.security.SessionContext;
import cmart.util.Money;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Daily / profit / end-of-day aggregates for Reports panel.
 */
public class BusinessReportService {

    private final SaleDao saleDao = new SaleDao();
    private final ExpenseDao expenseDao = new ExpenseDao();

    public List<Sale> salesBetween(String fromDate, String toDate) throws SQLException {
        SessionContext.require(Permission.REPORT);
        return saleDao.findByCreatedDateRange(fromDate, toDate);
    }

    public Map<String, Double> salesByPayMethod(String fromDate, String toDate) throws SQLException {
        Map<String, Double> map = new LinkedHashMap<String, Double>();
        List<Sale> sales = salesBetween(fromDate, toDate);
        for (Sale sale : sales) {
            String method = sale.getPayMethod() == null ? "CASH" : sale.getPayMethod();
            double bill = parse(sale.getTotalBill());
            Double prev = map.get(method);
            map.put(method, Money.round((prev == null ? 0 : prev) + bill));
        }
        return map;
    }

    public double totalSales(String fromDate, String toDate) throws SQLException {
        double total = 0;
        for (Sale sale : salesBetween(fromDate, toDate)) {
            total += parse(sale.getTotalBill());
        }
        return Money.round(total);
    }

    public double totalDiscounts(String fromDate, String toDate) throws SQLException {
        double total = 0;
        for (Sale sale : salesBetween(fromDate, toDate)) {
            total += parse(sale.getDiscountAmount());
        }
        return Money.round(total);
    }

    public double estimatedProfit(String fromDate, String toDate) throws SQLException {
        SessionContext.require(Permission.REPORT);
        double profit = 0;
        for (Sale sale : salesBetween(fromDate, toDate)) {
            List<CartItem> lines = saleDao.findCartByInvoice(sale.getInvoiceId());
            for (CartItem line : lines) {
                double qty = parse(line.getQty());
                double unit = parse(line.getUnitPrice());
                double cost = parse(line.getUnitCost());
                double lineDisc = parse(line.getLineDiscount());
                profit += (unit * qty) - (cost * qty) - lineDisc;
            }
            profit -= parse(sale.getDiscountAmount());
        }
        return Money.round(profit);
    }

    public double expensesBetween(String fromDate, String toDate) throws SQLException {
        SessionContext.require(Permission.REPORT);
        List<Expense> list = expenseDao.queryByDate(fromDate, toDate);
        double total = 0;
        for (Expense e : list) {
            total += parse(e.getAmount());
        }
        return Money.round(total);
    }

    public String endOfDaySummary(String day) throws SQLException {
        SessionContext.require(Permission.REPORT);
        String d = day == null || day.trim().isEmpty() ? today() : day.trim();
        StringBuilder sb = new StringBuilder();
        sb.append("End of day — ").append(d).append('\n');
        sb.append("Sales total: ").append(Money.format(totalSales(d, d))).append('\n');
        sb.append("Discounts: ").append(Money.format(totalDiscounts(d, d))).append('\n');
        sb.append("Est. profit: ").append(Money.format(estimatedProfit(d, d))).append('\n');
        sb.append("Expenses: ").append(Money.format(expensesBetween(d, d))).append('\n');
        Map<String, Double> byPay = salesByPayMethod(d, d);
        sb.append("By pay method:\n");
        for (Map.Entry<String, Double> e : byPay.entrySet()) {
            sb.append("  ").append(e.getKey()).append(": ").append(Money.format(e.getValue())).append('\n');
        }
        return sb.toString();
    }

    public List<String[]> salesRowsForCsv(String fromDate, String toDate) throws SQLException {
        List<String[]> rows = new ArrayList<String[]>();
        for (Sale sale : salesBetween(fromDate, toDate)) {
            rows.add(new String[] {
                sale.getInvoiceId(),
                sale.getCustomerName(),
                sale.getTotalBill(),
                sale.getStatus(),
                sale.getPayMethod(),
                sale.getDiscountAmount(),
                sale.getPaidAmount(),
                sale.getCreatedAt()
            });
        }
        return rows;
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }

    public static String daysAgo(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -days);
        return new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
    }

    private static double parse(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
