package com.empik.exceptions;

public class CouponNotValidForCountryException extends RuntimeException {
    public CouponNotValidForCountryException(String couponCode, String countryCode) {
        super("Coupon '" + couponCode + "' is not valid for country '" + countryCode + "'.");
    }
}