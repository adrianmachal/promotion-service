package com.empik.coupon.api;


import javax.validation.constraints.*;
import java.time.Instant;
import java.util.Set;

public record CreateCouponRequest(
    @NotBlank(message = "Coupon code cannot be blank.")
    String couponCode,

    Integer maxUses,

    Set<@Size(min = 2, max = 2, message = "Country code must be a 2-letter ISO code.") String> allowedCountries,

    @Future(message = "Expiration date must be in the future.")
    Instant expiresAt
) {}