package com.resumeanalyzer.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrongPasswordValidatorTest {

    @Test
    void acceptsStrongPassword() {
        assertTrue(StrongPasswordValidator.isStrong("Str0ng#Pass"));
    }

    @Test
    void rejectsTooShortOrTooLong() {
        assertFalse(StrongPasswordValidator.isStrong("Ab1#xyz"));
        assertFalse(StrongPasswordValidator.isStrong("Aa1#" + "x".repeat(70)));
    }

    @Test
    void rejectsMissingCharacterClasses() {
        assertFalse(StrongPasswordValidator.isStrong("alllowercase1#"));
        assertFalse(StrongPasswordValidator.isStrong("ALLUPPERCASE1#"));
        assertFalse(StrongPasswordValidator.isStrong("NoDigitsHere#"));
        assertFalse(StrongPasswordValidator.isStrong("NoSpecial123"));
    }

    @Test
    void rejectsWhitespaceAndNull() {
        assertFalse(StrongPasswordValidator.isStrong("Has Space1#"));
        assertFalse(StrongPasswordValidator.isStrong(null));
    }

    @Test
    void nullIsLeftToNotBlank() {
        assertTrue(new StrongPasswordValidator().isValid(null, null));
    }
}
