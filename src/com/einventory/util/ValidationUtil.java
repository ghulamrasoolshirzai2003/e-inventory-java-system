package com.einventory.util;

import java.util.regex.Pattern;

/**
 * Input validation helpers for user accounts, products, and promotions.
 */
public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[A-Za-z0-9._-]{3,24}$");
    private static final Pattern PROMO_CODE_PATTERN =
            Pattern.compile("^[A-Za-z0-9_-]{3,20}$");

    private ValidationUtil() {
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidPromoCode(String code) {
        return code != null && PROMO_CODE_PATTERN.matcher(code.trim()).matches();
    }

    public static boolean isNonBlank(String text) {
        return text != null && !text.trim().isEmpty();
    }
}
