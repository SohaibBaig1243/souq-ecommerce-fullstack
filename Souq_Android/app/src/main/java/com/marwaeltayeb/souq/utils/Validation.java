package com.marwaeltayeb.souq.utils;

import android.text.TextUtils;
import android.util.Patterns;

public class Validation {

    private static final int PASSWORD_MIN_LENGTH = 8;
    private static final int NAME_MIN_LENGTH = 3;

    private Validation() {
    }

    /**
     * Validates an email address using the standard Android email pattern.
     *
     * @param email The email to validate.
     * @return true if the email is valid, false otherwise.
     */
    public static boolean isValidEmail(String email) {
        // A null or empty string is not a valid email.
        if (TextUtils.isEmpty(email)) {
            return false;
        }
        // Use the standard Android email pattern for validation.
        // .matches() returns true if the pattern is a match.
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= PASSWORD_MIN_LENGTH;
    }

    public static boolean isValidName(String name) {
        return name != null && name.length() >= NAME_MIN_LENGTH;
    }
}
