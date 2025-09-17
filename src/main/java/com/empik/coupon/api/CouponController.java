package com.empik.coupon.api;

import com.empik.coupon.CouponService;
import com.empik.coupon.NewCouponCommand;
import com.empik.geolocation.GeoLocationService;
import com.empik.ip.HeaderBasedClientIpResolver;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/coupons")
class CouponController {
    private final CouponService couponService;
    private final GeoLocationService geoLocationService;
    private final HeaderBasedClientIpResolver clientIpResolver;

    @PostMapping
    public ResponseEntity<Void> create(@RequestBody @Valid CreateCouponRequest request) {
        NewCouponCommand command = NewCouponCommand.builder()
                .couponCode(request.couponCode())
                .allowedCountries(request.allowedCountries())
                .expiresAt(request.expiresAt())
                .maxUses(request.maxUses()).build();
        couponService.newCoupon(command);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/{couponCode}/use")
    public ResponseEntity<Void> useCoupon(
            @PathVariable String couponCode,
            HttpServletRequest request) {

        String ipAddress = clientIpResolver.resolve(request);
        String countryCode = geoLocationService.getCountryCodeFromIp(ipAddress);
        couponService.useCoupon(couponCode, countryCode);

        return ResponseEntity.ok().build();
    }
}
