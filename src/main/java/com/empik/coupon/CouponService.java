package com.empik.coupon;

import com.empik.exceptions.CouponAlreadyExistsException;
import com.empik.exceptions.CouponNotFoundException;
import com.empik.exceptions.CouponNotValidForCountryException;
import com.empik.exceptions.CouponUsageLimitExceededException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CouponService {
    private final CouponRepository couponRepository;
    private final Clock clock;

    @Transactional
    public void newCoupon(NewCouponCommand newCoupon){
        if (couponRepository.existsByCode(newCoupon.couponCode())) {
            throw new CouponAlreadyExistsException(newCoupon.couponCode());
        }
        Coupon coupon = Coupon.create(newCoupon.couponCode(), newCoupon.maxUses(), newCoupon.allowedCountries(), Instant.now(clock));
        couponRepository.save(coupon);
    }

    @Transactional
    public void useCoupon(String couponCode, String countryCode) {
        Coupon coupon = couponRepository.findCouponByCode(couponCode)
                .orElseThrow(() -> new CouponNotFoundException(couponCode));

        if (!coupon.isAllowedForCountry(countryCode)) {
            throw new CouponNotValidForCountryException(couponCode, countryCode);
        }

        int updatedRows = couponRepository.useCoupon(coupon.getId());
        if (updatedRows == 0) {
            throw new CouponUsageLimitExceededException(couponCode);
        }
    }
}
