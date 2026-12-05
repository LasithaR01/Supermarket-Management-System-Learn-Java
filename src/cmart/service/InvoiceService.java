package cmart.service;

import cmart.dao.CustomerDao;
import cmart.dao.CustomerPaymentDao;
import cmart.dao.SaleDao;
import cmart.model.InvoiceFilter;
import cmart.model.Sale;
import cmart.security.Permission;
import cmart.security.SessionContext;
import cmart.util.CreditRules;
import cmart.util.Money;
import cmart.util.Validation;
import java.sql.SQLException;
import java.util.List;

/**
 * Invoice list / search / collect-payment rules. UI must not contain SQL.
 */
public class InvoiceService {

    private final SaleDao saleDao = new SaleDao();
    private final CustomerDao customerDao = new CustomerDao();
    private final CustomerPaymentDao paymentDao = new CustomerPaymentDao();

    public List<Sale> listAll() throws SQLException {
        SessionContext.require(Permission.INVOICE);
        return saleDao.findAll();
    }

    public List<Sale> search(InvoiceFilter filter) throws SQLException {
        SessionContext.require(Permission.INVOICE);
        return saleDao.findByFilter(filter);
    }

    public Sale getByInvoice(String invoiceId) throws SQLException {
        SessionContext.require(Permission.INVOICE);
        if (Validation.isBlank(invoiceId)) {
            throw new IllegalArgumentException("Invoice number is required.");
        }
        return saleDao.findByInvoiceId(invoiceId.trim());
    }

    /**
     * Collect money against an UnPaid/Partial invoice; reduces customer credit balance.
     */
    public void collectPayment(String invoiceId, double amount, String payMethod) throws SQLException {
        SessionContext.require(Permission.INVOICE);
        if (amount <= 0) {
            throw new IllegalArgumentException("Collect amount must be greater than zero.");
        }
        Sale sale = saleDao.findByInvoiceId(invoiceId == null ? "" : invoiceId.trim());
        if (sale == null) {
            throw new IllegalArgumentException("Invoice not found.");
        }
        String status = sale.getStatus() == null ? "" : sale.getStatus().trim();
        if (!"UnPaid".equalsIgnoreCase(status) && !"Partial".equalsIgnoreCase(status)) {
            throw new IllegalArgumentException("Only UnPaid / Partial invoices can collect payment.");
        }
        double due;
        try {
            due = Double.parseDouble(sale.getBalance() == null ? "0" : sale.getBalance().trim());
        } catch (NumberFormatException e) {
            due = 0;
        }
        double remaining = CreditRules.dueRemaining(due, amount);
        double alreadyPaid;
        try {
            alreadyPaid = Double.parseDouble(sale.getPaidAmount() == null ? "0" : sale.getPaidAmount().trim());
        } catch (NumberFormatException e) {
            alreadyPaid = 0;
        }
        double newPaid = Money.round(alreadyPaid + amount);
        double bill;
        try {
            bill = Double.parseDouble(sale.getTotalBill().trim());
        } catch (NumberFormatException e) {
            bill = 0;
        }
        String newStatus = CreditRules.paymentStatus(bill, newPaid);
        String newBalance = Money.format(remaining);
        if ("Paid".equals(newStatus)) {
            newBalance = Money.format(0);
        }
        saleDao.updateSettlement(sale.getInvoiceId(), newStatus, newBalance, Money.format(newPaid));
        if (sale.getCustomerId() != null && sale.getCustomerId().trim().length() > 0) {
            customerDao.adjustCreditBalance(sale.getCustomerId(), -Money.round(amount));
        }
        String by = SessionContext.currentUser() == null ? "" : SessionContext.currentUser().getUsername();
        paymentDao.insert(sale.getCustomerId(), sale.getInvoiceId(), Money.format(amount),
                payMethod == null ? "CASH" : payMethod, "Collect on invoice", by);
        new AuditService().record(AuditService.PAYMENT_COLLECT, by,
                "Collected " + Money.format(amount) + " on invoice " + sale.getInvoiceId());
    }

    public List<Object[]> paymentHistory(String invoiceId) throws SQLException {
        SessionContext.require(Permission.INVOICE);
        if (Validation.isBlank(invoiceId)) {
            throw new IllegalArgumentException("Invoice number is required.");
        }
        return paymentDao.findByInvoice(invoiceId.trim());
    }
}
