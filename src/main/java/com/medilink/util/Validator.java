package com.medilink.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/** Input checks used by every form before anything reaches the database. */
public final class Validator {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.]{3,30}$");

    private Validator() { }

    public static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) throw new ValidationException(field + " is required.");
        return value.trim();
    }

    public static String requireMaxLength(String value, String field, int max) {
        String v = requireNonBlank(value, field);
        if (v.length() > max) throw new ValidationException(field + " must be at most " + max + " characters.");
        return v;
    }

    public static int parsePositiveInt(String value, String field) {
        int n = parseInt(value, field);
        if (n <= 0) throw new ValidationException(field + " must be greater than zero.");
        return n;
    }

    public static int parseNonNegativeInt(String value, String field) {
        int n = parseInt(value, field);
        if (n < 0) throw new ValidationException(field + " cannot be negative.");
        return n;
    }

    public static BigDecimal parsePrice(String value, String field) {
        String v = requireNonBlank(value, field);
        try {
            BigDecimal price = new BigDecimal(v);
            if (price.signum() < 0) throw new ValidationException(field + " cannot be negative.");
            if (price.compareTo(new BigDecimal("99999999.99")) > 0) {
                throw new ValidationException(field + " is too large.");
            }
            return price.setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number, for example 12.50.");
        }
    }

    /** Email is optional: blank returns null, otherwise it must look valid. */
    public static String optionalEmail(String value) {
        if (value == null || value.isBlank()) return null;
        String v = value.trim();
        if (!EMAIL.matcher(v).matches()) throw new ValidationException("Email address is not valid.");
        return v;
    }

    public static String username(String value) {
        String v = requireNonBlank(value, "Username");
        if (!USERNAME.matcher(v).matches()) {
            throw new ValidationException("Username must be 3-30 letters, digits, dots or underscores.");
        }
        return v;
    }

    public static String password(String value) {
        if (value == null || value.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        return value;
    }

    private static int parseInt(String value, String field) {
        String v = requireNonBlank(value, field);
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number.");
        }
    }
}
