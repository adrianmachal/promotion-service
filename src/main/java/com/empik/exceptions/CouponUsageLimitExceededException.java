package com.empik.exceptions;

public class CouponUsageLimitExceededException extends RuntimeException {
    public CouponUsageLimitExceededException(String couponCode) {
        super("Usage limit for coupon '" + couponCode + "' has been reached.");
    }
}