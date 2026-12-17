package com.pe.advanced.api.rest.search.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Two fields of one type describe a range, and the earlier one must not be the later one.
 * <p>
 * It sits on the class rather than on a field because neither field is wrong on its own: a
 * January date and a December date are both perfectly good dates, and only their order is the
 * mistake. A constraint on a field is handed the field's value and nothing else, so it cannot
 * see the pair; a constraint on the class is handed the whole object, which is the only reason
 * the two field names have to be written out here as strings.
 * <p>
 * Both fields absent, or either one of them, satisfies this. A half-open range is the ordinary
 * way to ask for everything since a date, and a missing value that is actually required is the
 * business of that field's own constraint - reporting it twice describes one mistake as two.
 */
@Documented
@Constraint(validatedBy = DateRangeValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(DateRange.List.class)
public @interface DateRange {

    /** The name of the property that begins the range. */
    String from();

    /** The name of the property that ends it. */
    String to();

    String message() default "must not describe a range that ends before it begins.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * One class can describe more than one range, which is why this exists at all: a type with
     * both a creation range and an update range declares the constraint twice.
     */
    @Documented
    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface List {

        DateRange[] value();
    }
}
