package com.empik.coupon;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

interface CouponRepository extends CrudRepository<Coupon, Long> {
    Optional<Coupon> findCouponByCode(String code);

    @Modifying
    @Query("""
        UPDATE Coupon c SET c.currentUses = c.currentUses + 1 
        WHERE c.id = :id 
        AND (c.maxUses IS NULL OR c.currentUses < c.maxUses)
    """)
    int useCoupon(@Param("id") Long id);

    boolean existsByCode(String couponCode);
}
