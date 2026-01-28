package com.technonext.tripfinder.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RequiredFieldValidator implements ConstraintValidator<RequiredField, Object> {

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        switch (value) {
            case null -> {
                return false;
            }
            case String s when s.isEmpty() -> {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("Field cannot be empty").addConstraintViolation();
                return false;
            }
            default -> {
            }
        }
        return true;
    }
}
