package cmart.service;

import cmart.dao.ExpenseDao;
import cmart.model.Expense;
import cmart.security.Permission;
import cmart.security.SessionContext;
import cmart.util.Money;
import cmart.util.Validation;
import java.sql.SQLException;
import java.util.List;

public class ExpenseService {

    private final ExpenseDao expenseDao = new ExpenseDao();

    public List<Expense> listAll() throws SQLException {
        SessionContext.require(Permission.EXPENSE);
        return expenseDao.findAll();
    }

    public List<Expense> listByDate(String fromDate, String toDate) throws SQLException {
        SessionContext.require(Permission.EXPENSE);
        return expenseDao.queryByDate(fromDate, toDate);
    }

    public void add(String date, String category, double amount, String note) throws SQLException {
        SessionContext.require(Permission.EXPENSE);
        if (Validation.isBlank(date)) {
            throw new IllegalArgumentException("Expense date is required (YYYY-MM-DD).");
        }
        if (Validation.isBlank(category)) {
            throw new IllegalArgumentException("Category is required.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        Expense expense = new Expense();
        expense.setExpenseDate(date.trim());
        expense.setCategory(category.trim());
        expense.setAmount(Money.format(amount));
        expense.setNote(note == null ? "" : note.trim());
        expense.setCreatedBy(SessionContext.currentUser() == null ? "" : SessionContext.currentUser().getUsername());
        expenseDao.insert(expense);
        new AuditService().record(AuditService.EXPENSE_ADD, expense.getCreatedBy(),
                category.trim() + " " + Money.format(amount));
    }

    public void delete(int id) throws SQLException {
        SessionContext.require(Permission.EXPENSE);
        expenseDao.delete(id);
    }

    public double sumAmounts(List<Expense> expenses) {
        double total = 0;
        if (expenses == null) {
            return 0;
        }
        for (Expense e : expenses) {
            try {
                total += Double.parseDouble(e.getAmount().trim());
            } catch (Exception ignored) {
            }
        }
        return Money.round(total);
    }
}
