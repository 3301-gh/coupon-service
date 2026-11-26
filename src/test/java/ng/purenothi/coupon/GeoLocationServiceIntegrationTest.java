package ng.purenothi.coupon;

import ng.purenothi.coupon.exception.InvalidIpAddressException;
import ng.purenothi.coupon.service.GeoLocationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;


@SpringBootTest
public class GeoLocationServiceIntegrationTest {

    @Autowired
    private GeoLocationService geoLocationService;

    @Test
    void shouldReturnValidCountry() {
        Optional<String> maybeResponse = geoLocationService.getCountry("185.234.210.211");
        assert (maybeResponse.isPresent());
        assert ("PL".equalsIgnoreCase(maybeResponse.get()));
    }

    @Test
    void shouldFailForLocalhost(){
        Exception exception = assertThrows(InvalidIpAddressException.class, () -> {
            geoLocationService.getCountry("127.0.0.1");
        });
    }
}
