package id.harissabil.locapan_backend.validator;

import java.lang.annotation.*;

import jakarta.validation.Payload;
import jakarta.validation.Constraint;


@Documented
@Constraint(validatedBy = FutureDateValidator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER})
public @interface FutureDate {
    Class<? extends Payload>[] payload() default {};

    Class<?>[] groups() default {};

    String message() default "Date must be in the future";
}



