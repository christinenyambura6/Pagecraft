package com.pagecraft.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.nio.charset.StandardCharsets;

public class PasswordPolicyValidator
        implements ConstraintValidator<PasswordPolicy, String> {

    @Override
    public boolean isValid(
            String password,
            ConstraintValidatorContext context
    ) {
        if (password == null) {
            return true;
        }

        return password.length() >= 12
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
