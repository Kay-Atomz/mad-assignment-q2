package com.example.contactmanager.ValidationHelper;
import java.util.regex.Pattern;

public class ValidationHelper {


    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );


    public static ValidationResult validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new ValidationResult(false, "Name is required");
        }

        if (!NAME_PATTERN.matcher(name.trim()).matches()) {
            return new ValidationResult(false, "Name must contain only letters and spaces");
        }

        if (name.trim().length() < 2) {
            return new ValidationResult(false, "Name must be at least 2 characters");
        }

        return new ValidationResult(true, null);
    }

    /**
     * Validates phone number field
     * Rules: Not empty, exactly 10 digits, numeric only
     */
    public static ValidationResult validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return new ValidationResult(false, "Phone number is required");
        }

        String cleanPhone = phone.replaceAll("[^0-9]", "");

        if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
            return new ValidationResult(false, "Phone number must be exactly 10 digits");
        }

        return new ValidationResult(true, null);
    }

    /**
     * Validates email field
     * Rules: Not empty, valid email format
     */
    public static ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return new ValidationResult(false, "Email is required");
        }

        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return new ValidationResult(false, "Invalid email format (example@domain.com)");
        }

        return new ValidationResult(true, null);
    }

    /**
     * Inner class to hold validation results
     */
    public static class ValidationResult {
        private final boolean isValid;
        private final String errorMessage;

        public ValidationResult(boolean isValid, String errorMessage) {
            this.isValid = isValid;
            this.errorMessage = errorMessage;
        }

        public boolean isValid() {
            return isValid;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}