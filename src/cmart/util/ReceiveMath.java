package cmart.util;

/**
 * Partial purchase-order receive helpers.
 */
public final class ReceiveMath {

    private ReceiveMath() {
    }

    public static double remaining(double ordered, double alreadyReceived) {
        double left = Money.round(ordered - alreadyReceived);
        return left < 0 ? 0 : left;
    }

    public static double applyReceive(double ordered, double alreadyReceived, double incoming) {
        if (incoming <= 0) {
            throw new IllegalArgumentException("Receive qty must be greater than zero.");
        }
        double left = remaining(ordered, alreadyReceived);
        if (incoming > left) {
            throw new IllegalArgumentException(
                    "Cannot receive more than remaining (" + left + ").");
        }
        return Money.round(alreadyReceived + incoming);
    }

    public static boolean isFullyReceived(double ordered, double received) {
        return remaining(ordered, received) <= 0.0001;
    }
}
