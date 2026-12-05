package cmart.util;

/**
 * Shared name/phone validation for Customer / Supplier / Employee.
 */
public final class PartyValidation {

    private PartyValidation() {
    }

    public static void requireName(String name, String label) {
        if (Validation.isBlank(name)) {
            throw new IllegalArgumentException(label + " name is required.");
        }
        if (name.trim().length() < 2) {
            throw new IllegalArgumentException(label + " name must be at least 2 characters.");
        }
    }

    public static void requirePhone(String phone, String label) {
        if (Validation.isBlank(phone)) {
            throw new IllegalArgumentException(label + " phone is required.");
        }
        String digits = phone.trim().replaceAll("[^0-9+]", "");
        int count = 0;
        for (int i = 0; i < digits.length(); i++) {
            if (Character.isDigit(digits.charAt(i))) {
                count++;
            }
        }
        if (count < 7) {
            throw new IllegalArgumentException(label + " phone must include at least 7 digits.");
        }
    }
}
