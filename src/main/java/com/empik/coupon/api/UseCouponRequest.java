package com.empik.coupon.api;
import javax.validation.constraints.NotBlank;

public record UseCouponRequest(
    @NotBlank(message = "Country code cannot be blank.")
    String countryCode) {}