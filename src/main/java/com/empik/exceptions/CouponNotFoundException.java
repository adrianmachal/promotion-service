package com.empik.exceptions;

public class CouponNotFoundException extends RuntimeException {
    public CouponNotFoundException(String couponCode) {
        super("Coupon with code '" + couponCode + "' does not exist.");
    }
}