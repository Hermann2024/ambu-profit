package com.profitambu.cpam.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiredPlan {
    String[] plans() default {}; // Plans required to access this endpoint
    String feature() default ""; // Feature name for logging
}