package com.roombooking.util;

import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
        Pattern.compile("^[+]?[0-9]{8,15}$");

    private ValidationUtil() {}

    public static boolean isEmail(String v)    { return v != null && EMAIL_PATTERN.matcher(v.trim()).matches(); }
    public static boolean isPhone(String v)    { return v != null && PHONE_PATTERN.matcher(v.replaceAll("\\s", "")).matches(); }
    public static boolean notEmpty(String v)   { return v != null && !v.isBlank(); }
    public static boolean isPositive(String v) {
        try { return Double.parseDouble(v) > 0; } catch (Exception e) { return false; }
    }

    /**
     * Returns a validation warning message for customer fields.
     * Returns null if everything is valid.
     */
    public static String validateCustomer(String name, String phone, String email) {
        if (!notEmpty(name))   return "Full Name is required.";
        if (notEmpty(phone) && !isPhone(phone))
            return "Phone number format is invalid (8-15 digits, optionally starting with +).";
        if (notEmpty(email) && !isEmail(email))
            return "Email format is invalid (e.g. user@example.com).";
        return null; // all valid
    }
}