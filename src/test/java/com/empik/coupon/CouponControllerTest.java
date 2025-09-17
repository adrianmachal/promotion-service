package com.empik.coupon;

import com.empik.coupon.api.CreateCouponRequest;
import com.empik.exceptions.ErrorResponse;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWireMock(port = 0)
class CouponControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;
    @Autowired
    private CouponRepository couponRepository;
    @Autowired
    private Clock clock;
    private final String testIp = "8.8.8.8";
    private final String expectedCountryCode = "PL";

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("geolocation.api.url", () -> "http://localhost:${wiremock.server.port}/json/");
    }

    @BeforeEach
    void setUp() {
        couponRepository.deleteAll();
        WireMock.reset();
    }

    @Test
    void shouldCreateCouponAndPersistInDatabase() {
        //given
        CreateCouponRequest request = new CreateCouponRequest(
                "PROMO25",
                null,
                Set.of("PL"),
                Instant.now(clock).plusSeconds(3600)
        );

        //when
        ResponseEntity<Void> response = restTemplate.postForEntity(
                "/api/v1/coupons", request, Void.class);

        //then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Optional<Coupon> savedCouponOpt = couponRepository.findCouponByCode("PROMO25");
        assertThat(savedCouponOpt).isPresent();
    }

    @Test
    void shouldNotCreateNewCouponWhenCodeExists() {
        //given
        CreateCouponRequest firstCoupon = new CreateCouponRequest(
                "PROMO25",
                null,
                Set.of("PL"),
                Instant.now(clock).plusSeconds(3600)
        );
        CreateCouponRequest secondCouponWithTheSameName = new CreateCouponRequest(
                "PrOmo25",
                null,
                Set.of("PL", "CZ"),
                Instant.now(clock).plusSeconds(3600)
        );

        //when
        restTemplate.postForEntity(
                "/api/v1/coupons", firstCoupon, Void.class);

        ResponseEntity<ErrorResponse> response = restTemplate.postForEntity(
                "/api/v1/coupons", secondCouponWithTheSameName, ErrorResponse.class);

        //then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().message()).contains("already exist");
        assertThat(couponRepository.findAll()).size().isEqualTo(1);
    }

    @Test
    void shouldUseCouponSuccessfullyWhenCountryMatchesAndLimitIsNotExceeded() {
        //GIVEN
        Coupon coupon = Coupon.create("WINTER_SALE", 150, Set.of("PL", "DE"), Instant.now(clock));
        couponRepository.save(coupon);

        givenCountryCode(testIp, expectedCountryCode);

        HttpEntity<Void> requestEntity = givenApiHeader(testIp);


        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/coupons/WINTER_SALE/use",
                HttpMethod.POST,
                requestEntity,
                Void.class
        );


        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);


        Optional<Coupon> usedCouponOpt = couponRepository.findCouponByCode("WINTER_SALE");
        assertThat(usedCouponOpt).isPresent();
        assertThat(usedCouponOpt.get().getMaxUses()).isEqualTo(150);
        assertThat(usedCouponOpt.get().getCurrentUses()).isEqualTo(1);

        verify(1, getRequestedFor(urlEqualTo("/json/" + testIp)));
    }

    @Test
    void shouldUseCouponSuccessfullyWhenProvidedCouponCodeWithDifferentSensitive() {
        //GIVEN
        Coupon coupon = Coupon.create("WINTER_SALE", 150, Set.of("PL", "DE"), Instant.now(clock));
        couponRepository.save(coupon);

        givenCountryCode(testIp, expectedCountryCode);

        HttpEntity<Void> requestEntity = givenApiHeader(testIp);


        restTemplate.exchange(
                "/api/v1/coupons/WINTER_SALE/use",
                HttpMethod.POST,
                requestEntity,
                Void.class
        );
        restTemplate.exchange(
                "/api/v1/coupons/WinTEr_SAle/use",
                HttpMethod.POST,
                requestEntity,
                Void.class
        );
        Optional<Coupon> usedCouponOpt = couponRepository.findCouponByCode("WINTER_SALE");
        assertThat(usedCouponOpt).isPresent();
        assertThat(usedCouponOpt.get().getMaxUses()).isEqualTo(150);
        assertThat(usedCouponOpt.get().getCurrentUses()).isEqualTo(2);

        verify(2, getRequestedFor(urlEqualTo("/json/" + testIp)));
    }

    @Test
    void shouldReturnNotFoundWhenCouponDoesNotExist() {
        // WHEN
        String testIp = "8.8.8.8";
        String expectedCountryCode = "PL";

        givenCountryCode(testIp, expectedCountryCode);

        HttpEntity<Void> requestEntity = givenApiHeader(testIp);


        ResponseEntity<ErrorResponse> response = restTemplate.exchange(
                "/api/v1/coupons/NOT_EXISTING_COUPON/use",
                HttpMethod.POST,
                requestEntity,
                ErrorResponse.class
        );

        // THEN
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().message()).contains("does not exist");
    }

    @Test
    void shouldReturnBadRequestWhenCountryIsNotAllowed() {
        // GIVEN
        Coupon coupon = Coupon.create("EURO_TRIP", 100, Set.of("DE", "GB"), Instant.now(clock));
        couponRepository.save(coupon);

        givenCountryCode(testIp, expectedCountryCode);

        HttpEntity<Void> requestEntity = givenApiHeader(testIp);

        // WHEN
        ResponseEntity<ErrorResponse> response = restTemplate.exchange(
                "/api/v1/coupons/EURO_TRIP/use",
                HttpMethod.POST,
                requestEntity,
                ErrorResponse.class
        );

        // THEN
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().message()).contains("is not valid for country");
    }

    @Test
    void shouldReturnUnprocessableEntityWhenCouponLimitIsExceeded() {
        // GIVEN
        Coupon coupon = Coupon.create("ONE_TIME_DEAL", 1, Set.of("PL"), Instant.now(clock));
        coupon.setCurrentUses(1);
        couponRepository.save(coupon);

        givenCountryCode(testIp, expectedCountryCode);

        HttpEntity<Void> requestEntity = givenApiHeader(testIp);

        // WHEN
        ResponseEntity<ErrorResponse> response = restTemplate.exchange(
                "/api/v1/coupons/ONE_TIME_DEAL/use",
                HttpMethod.POST,
                requestEntity,
                ErrorResponse.class
        );

        // THEN
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().message()).contains("Usage limit for coupon");

        Coupon finalCouponState = couponRepository.findCouponByCode("ONE_TIME_DEAL").get();
        assertThat(finalCouponState.getCurrentUses()).isEqualTo(1);
    }

    private HttpEntity<Void> givenApiHeader(String testIp) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Forwarded-For", testIp);
        return new HttpEntity<>(headers);
    }

    private static void givenCountryCode(String testIp, String userCountryCode) {
        WireMock.stubFor(get(urlEqualTo("/json/" + testIp))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\": \"success\", \"countryCode\": \"" + userCountryCode + "\"}")));
    }
}