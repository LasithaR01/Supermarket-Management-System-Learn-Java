package cmart.util;

/**
 * Payment status and due/change math for credit-aware checkout.
 */
public final class CreditRules {

    private CreditRules() {
    }

    public static String paymentStatus(double billTotal, double paid) {
        if (paid <= 0.0) {
            return "UnPaid";
        }
        if (billTotal > paid) {
            return "Partial";
        }
        return "Paid";
    }

    /**
     * For UnPaid/Partial: amount still owed. For Paid: change given (paid − bill).
     */
    public static double balanceForSale(double billTotal, double paid) {
        billTotal = Money.round(billTotal);
        paid = Money.round(paid);
        if (paid < billTotal) {
            return Money.round(billTotal - paid);
        }
        return Money.round(paid - billTotal);
    }

    public static boolean isCreditSale(double billTotal, double paid) {
        return Money.round(paid) < Money.round(billTotal);
    }

    public static double dueRemaining(double currentDue, double collectAmount) {
        double due = Money.round(currentDue);
        double collect = Money.round(collectAmount);
        if (collect < 0) {
            throw new IllegalArgumentException("Collect amount can't be negative.");
        }
        if (collect > due) {
            throw new IllegalArgumentException("Collect amount exceeds remaining due.");
        }
        return Money.round(due - collect);
    }
}
