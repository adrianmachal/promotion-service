package com.empik.coupon;


import lombok.Builder;

import java.time.Instant;
import java.util.Set;
@Builder
public record NewCouponCommand(String couponCode, Integer maxUses,
                               Set<String> allowedCountries,
                               Instant expiresAt) {}