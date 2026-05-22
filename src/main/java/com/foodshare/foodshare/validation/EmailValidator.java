package com.foodshare.foodshare.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmailValidator implements ConstraintValidator<ValidEmail, String> {

    // Advanced regex allowing specific professional characters, rejecting consecutive dots, ending dots, etc.
    private static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,10}$";
    private static final Pattern PATTERN = Pattern.compile(EMAIL_PATTERN);

    // Hardcoded list of common disposable email domains
    private static final List<String> DISPOSABLE_DOMAINS = Arrays.asList(
            "10minutemail.com", "yopmail.com", "guerrillamail.com", "mailinator.com",
            "tempmail.com", "dropmail.me", "maildrop.cc", "getnada.com", "dispostable.com",
            "throwawaymail.com", "temp-mail.org", "trashmail.com"
    );

    @Override
    public void initialize(ValidEmail constraintAnnotation) {
    }

    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        // 1. Regex Validation
        Matcher matcher = PATTERN.matcher(email);
        if (!matcher.matches()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Please enter a valid structured email without spaces or invalid symbols.")
                   .addConstraintViolation();
            return false;
        }

        // 2. Prevent consecutive dots in local part or domain part
        if (email.contains("..")) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Email cannot contain consecutive dots.")
                   .addConstraintViolation();
            return false;
        }

        // 3. Extract domain
        String[] parts = email.split("@");
        if (parts.length != 2) {
            return false; // Multiple @ symbols, caught by regex but just in case
        }
        
        String localPart = parts[0];
        String domainPart = parts[1].toLowerCase();

        // 4. Reject if local part starts or ends with dot
        if (localPart.startsWith(".") || localPart.endsWith(".")) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Email local part cannot start or end with a dot.")
                   .addConstraintViolation();
            return false;
        }

        // 5. Disposable Email Check
        if (DISPOSABLE_DOMAINS.contains(domainPart)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Disposable, temporary, or trash email addresses are not allowed.")
                   .addConstraintViolation();
            return false;
        }

        return true;
    }
}
