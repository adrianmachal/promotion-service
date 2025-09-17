package com.empik.coupon;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    @CreationTimestamp
    private Instant createdAt;
    private Integer maxUses;
    private Integer currentUses;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "coupon_countries", joinColumns = @JoinColumn(name = "coupon_id"))
    @Column(name = "country_code")
    private Set<String> allowedCountries = new HashSet<>();
    private Coupon(String code, Integer maxUses, Set<String> allowedCountries, Instant createdAt) {
        this.code = code;
        this.maxUses = maxUses;
        this.allowedCountries = allowedCountries;
        this.currentUses = 0;
        this.createdAt = createdAt;
    }
    public static Coupon create(String couponCode, Integer maxUses, Set<String> countryCode, Instant now) {
        Assert.hasText(couponCode, "Coupon code cannot be blank.");

        return new Coupon(couponCode, maxUses, countryCode, now);
    }

    public boolean isAllowedForCountry(String userCountryCode) {
        if (CollectionUtils.isEmpty(allowedCountries)) {
            return true;
        }

        return this.allowedCountries.contains(userCountryCode);
    }

}