CREATE TABLE coupon_countries (
                                  coupon_id BIGINT NOT NULL,
                                  country_code VARCHAR(2),
                                  CONSTRAINT fk_coupon_countries_on_coupon FOREIGN KEY (coupon_id) REFERENCES coupons (id)
);