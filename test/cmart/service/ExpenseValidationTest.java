package cmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cmart.model.Expense;
import cmart.util.Money;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class ExpenseValidationTest {

    @Test
    public void sumAmountsRoundsMoney() {
        ExpenseService service = new ExpenseService();
        List<Expense> list = new ArrayList<Expense>();
        Expense a = new Expense();
        a.setAmount("10.555");
        Expense b = new Expense();
        b.setAmount("1.445");
        list.add(a);
        list.add(b);
        assertEquals(Money.round(12.0), service.sumAmounts(list), 0.001);
    }
}
