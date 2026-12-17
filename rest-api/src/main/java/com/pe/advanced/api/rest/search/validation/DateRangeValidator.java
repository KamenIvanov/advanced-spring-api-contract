package com.pe.advanced.api.rest.search.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Reads the two named fields off whatever object carries the annotation and compares them.
 * <p>
 * The names arrive as strings, so they are resolved through the object's getters at validation
 * time. A name that does not resolve is a mistake in the annotation rather than in the request,
 * and it fails loudly here instead of quietly passing every request ever made.
 */
public class DateRangeValidator implements ConstraintValidator<DateRange, Object> {

    private String from;
    private String to;
    private String message;

    @Override
    public void initialize(DateRange annotation) {
        this.from = annotation.from();
        this.to = annotation.to();
        this.message = annotation.message();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        final var begin = read(value, from);
        final var end = read(value, to);

        if (begin == null || end == null) {
            return true;
        }

        if (begin.compareTo(end) <= 0) {
            return true;
        }

        // The default message names neither field, and a caller reading "describes a range that
        // ends before it begins" still has to guess which two parameters that was about.
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("'" + from + "' and '" + to + "' " + message)
                .addConstraintViolation();

        return false;
    }

    @SuppressWarnings("unchecked")
    private static Comparable<Object> read(Object target, String field) {
        final var getter = "get" + Character.toUpperCase(field.charAt(0)) + field.substring(1);

        final Object read;
        try {
            read = target.getClass().getMethod(getter).invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("@DateRange names '" + field + "', which " + target.getClass().getSimpleName() + " does not expose as " + getter + "().", e);
        }

        if (read != null && !(read instanceof Comparable)) {
            throw new IllegalStateException("@DateRange compares '" + field + "', which is not Comparable.");
        }

        return (Comparable<Object>) read;
    }
}
