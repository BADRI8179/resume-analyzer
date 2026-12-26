package com.resumeanalyzer.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    static final int MIN_LENGTH = 8;
    static final int MAX_LENGTH = 72;

    /** Null is left to @NotBlank so each rule reports its own message. */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || isStrong(value);
    }

    /** Pure function so it can be unit-tested without a Spring or validation context. */
    public static boolean isStrong(String p) {
        if (p == null || p.length() < MIN_LENGTH || p.length() > MAX_LENGTH) return false;
        boolean upper = false, lower = false, digit = false, special = false;
        for (int i = 0; i < p.length(); i++) {
            char c = p.charAt(i);
            if (Character.isWhitespace(c)) return false;
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
            else special = true;
        }
        return upper && lower && digit && special;
    }
}
