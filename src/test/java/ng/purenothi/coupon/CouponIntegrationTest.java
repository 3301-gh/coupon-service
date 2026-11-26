package ng.purenothi.coupon;

import ng.purenothi.coupon.infrastructure.CouponRedemptionRepository;
import ng.purenothi.coupon.infrastructure.CouponRepository;
import ng.purenothi.coupon.service.GeoLocationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;

@Testcontainers
@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CouponIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("coupon")
                    .withUsername("coupon_user")
                    .withPassword("coupon_password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private RestTestClient client;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private CouponRedemptionRepository redemptionRepository;

    @MockitoBean
    private GeoLocationService geoLocationService;

    @BeforeEach
    void setUp() {
        redemptionRepository.deleteAll();
        couponRepository.deleteAll();

        Mockito.when(geoLocationService.getCountry(anyString()))
                .thenReturn(Optional.of("PL"));
    }

    // Coupon creation
    @Test
    void shouldReturn2xxWhenRequestValid() {

        String request = """
                {
                    "code": "SUMMER20",
                    "maxUses": 100,
                    "countryCode": "PL"
                }
                """;

        client.post()
                .uri("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().is2xxSuccessful();
        assertEquals(1, couponRepository.count());
    }

    @Test
    void shouldReturn409WhenCouponAlreadyExistsSameValues() {

        String request = """
                {
                    "code": "SUMMER20",
                    "maxUses": 100,
                    "countryCode": "PL"
                }
                """;

        // First request
        client.post()
                .uri("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().is2xxSuccessful();

        // Second request - duplicate coupon
        client.post()
                .uri("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT);

        // Only one coupon should exist
        assertEquals(1, couponRepository.count());
    }

    @Test
    void shouldReturn409WhenCouponAlreadyExistsSecondLowercase() {

        String requestUppercase = """
                {
                    "code": "WINTER19",
                    "maxUses": 100,
                    "countryCode": "PL"
                }
                """;

        // First request
        client.post()
                .uri("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestUppercase)
                .exchange()
                .expectStatus().is2xxSuccessful();

        String requestLowercase = """
                {
                    "code": "winter19",
                    "maxUses": 100,
                    "countryCode": "PL"
                }
                """;

        // Second request - duplicate coupon
        client.post()
                .uri("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestLowercase)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT);

        // Only one coupon should exist
        assertEquals(1, couponRepository.count());
    }

    @Test
    void shouldReturn400WhenNonIso3166Alpha2Code() {

        String request = """
                {
                    "code": "SUMMER20",
                    "maxUses": 100,
                    "countryCode": "XX"
                }
                """;

        // First request
        client.post()
                .uri("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().is4xxClientError();
    }

    // Coupon redemption, happy path
    @Test
    void shouldRedeemCoupon() {

        String createRequest = """
                {
                    "code": "SUMMER20",
                    "maxUses": 100,
                    "countryCode": "PL"
                }
                """;

        // First createRequest
        client.post()
                .uri("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .body(createRequest)
                .exchange()
                .expectStatus().is2xxSuccessful();


        String redeemRequest = """
                {
                    "code": "SUMMER20",
                    "userId": "3572b457-fd14-449a-893b-fbf6dcc6a837"
                }
                """;

        client.post()
                .uri("/api/v1/coupons/redeem")
                .contentType(MediaType.APPLICATION_JSON)
                .body(redeemRequest)
                .exchange()
                .expectStatus().is2xxSuccessful();

    }

    @Test
    void shouldRedeemCouponOnceAndFail() {

        String createRequest = """
                {
                    "code": "SUMMER20",
                    "maxUses": 1,
                    "countryCode": "PL"
                }
                """;

        // First createRequest
        client.post()
                .uri("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .body(createRequest)
                .exchange()
                .expectStatus().is2xxSuccessful();


        String redeemRequest = """
                {
                    "code": "SUMMER20",
                    "userId": "3572b457-fd14-449a-893b-fbf6dcc6a837"
                }
                """;

        client.post()
                .uri("/api/v1/coupons/redeem")
                .contentType(MediaType.APPLICATION_JSON)
                .body(redeemRequest)
                .exchange()
                .expectStatus().is2xxSuccessful();

        client.post()
                .uri("/api/v1/coupons/redeem")
                .contentType(MediaType.APPLICATION_JSON)
                .body(redeemRequest)
                .exchange()
                .expectStatus().is4xxClientError();

    }

    @Test
    void shouldFailForNonEligibleCountry() {

        String createRequest = """
                {
                    "code": "SUMMER20",
                    "maxUses": 1,
                    "countryCode": "CN"
                }
                """;

        // First createRequest
        client.post()
                .uri("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .body(createRequest)
                .exchange()
                .expectStatus().is2xxSuccessful();


        String redeemRequest = """
                {
                    "code": "SUMMER20",
                    "userId": "3572b457-fd14-449a-893b-fbf6dcc6a837"
                }
                """;

        client.post()
                .uri("/api/v1/coupons/redeem")
                .contentType(MediaType.APPLICATION_JSON)
                .body(redeemRequest)
                .exchange()
                .expectStatus().is4xxClientError();

    }


}