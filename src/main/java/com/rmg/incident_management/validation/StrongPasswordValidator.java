package com.rmg.incident_management.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.ArrayList;
import java.util.List;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isBlank()) {
            return true;   // @NotBlank reports empty passwords
        }
        List<String> missing = new ArrayList<>();
        if (password.length() < 8) missing.add("at least 8 characters");
        if (password.chars().anyMatch(Character::isWhitespace)) missing.add("no spaces");
        if (password.chars().noneMatch(Character::isLowerCase)) missing.add("one lowercase letter");
        if (password.chars().noneMatch(Character::isUpperCase)) missing.add("one uppercase letter");
        if (password.chars().noneMatch(Character::isDigit)) missing.add("one number");
        if (password.chars().noneMatch(c -> !Character.isLetterOrDigit(c) && !Character.isWhitespace(c))) {
            missing.add("one special symbol (e.g. @ # $ % ! &)");
        }
        if (missing.isEmpty()) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("Password needs: " + String.join("; ", missing))
                .addConstraintViolation();
        return false;
    }
}