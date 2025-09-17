package com.empik.exceptions;

public class CouponAlreadyExistsException extends RuntimeException {
    public CouponAlreadyExistsException(String couponCode) {
        super("Coupon with code '" + couponCode + "' already exist.");
    }
}