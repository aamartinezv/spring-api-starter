package com.codewithmosh.store.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

//Create a customer annotation for Validation similar to @NotBlank, @Email, ...

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = LowercaseValidator.class)
public @interface Lowercase {
    String message() default "must be lowercase";
    Class<?>[] groups() default {};
    Class <? extends Payload>[] payload() default {};
}
/*
| Field     | Purpose                                                                                                                            |
| --------- | ---------------------------------------------------------------------------------------------------------------------------------- |
| `groups`  | Allows you to **categorize validations**. Example: `@NotNull(groups = {Create.class})`. Optional for normal use.                   |
| `payload` | Can be used to **carry metadata information** about the validation, e.g., severity. Usually empty. Most projects leave it as `{}`. |
*/