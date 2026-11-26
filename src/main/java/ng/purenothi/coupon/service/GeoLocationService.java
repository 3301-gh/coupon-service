package ng.purenothi.coupon.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ng.purenothi.coupon.exception.CouldNotResolveCountryException;
import ng.purenothi.coupon.exception.InvalidIpAddressException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

import static java.lang.String.format;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeoLocationService {

    private final RestClient restClient = RestClient.create();

    public Optional<String> getCountry(String ip) {
        try {

            CountryResponse response = restClient.get()
                    .uri(format("https://api.country.is/%s", ip))
                    .retrieve()
                    .body(CountryResponse.class);

            return Optional.ofNullable(response)
                    .map(CountryResponse::country);

        } catch (HttpClientErrorException.NotFound e) {
              throw new InvalidIpAddressException("Invalid (unresolvable) IP address");
        }
        catch (RestClientException e) {
            log.warn("GeoLocationService exception: ", e);
            throw new CouldNotResolveCountryException("Could not resolve country - problem with proxy");
        }
    }

    private record CountryResponse(String ip, String country) {
    }


}
