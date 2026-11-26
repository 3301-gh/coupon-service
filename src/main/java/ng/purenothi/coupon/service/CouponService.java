package ng.purenothi.coupon.service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ng.purenothi.coupon.api.dto.CreateCouponRequest;
import ng.purenothi.coupon.api.dto.CreateCouponResponse;
import ng.purenothi.coupon.api.dto.RedeemCouponRequest;
import ng.purenothi.coupon.entity.Coupon;
import ng.purenothi.coupon.mapper.CouponMapper;
import ng.purenothi.coupon.entity.CouponRedemption;
import ng.purenothi.coupon.exception.*;
import ng.purenothi.coupon.infrastructure.CouponRedemptionRepository;
import ng.purenothi.coupon.infrastructure.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

import static java.lang.String.format;
import static ng.purenothi.coupon.utils.CodeNormalizer.normalize;

@Slf4j
@RequiredArgsConstructor
@Service
public class CouponService {
    private final CouponMapper mapper;
    private final CouponRepository couponRepository;
    private final CouponRedemptionRepository redemptionRepository;
    private final GeoLocationService geoLocationService;

    @Transactional
    public CreateCouponResponse create(CreateCouponRequest createCouponRequest) {
        return mapper.toResponse(couponRepository.save(mapper.toDomain(createCouponRequest)));
    }

    @Transactional
    public void redeem(RedeemCouponRequest redeemCouponRequest, HttpServletRequest httpServletRequest) {

        Optional<Coupon> maybeCoupon = couponRepository.getByNormalizedCode(normalize(redeemCouponRequest.code()));

        Coupon coupon;
        if (maybeCoupon.isEmpty()) {
            throw new CouponDoesNotExistException(format("Coupon %s does not exist.", redeemCouponRequest.code()));
        } else
        {
            coupon = maybeCoupon.get();
        }

        if (redemptionRepository.hasUserRedeemedCoupon(redeemCouponRequest.userId(), normalize(redeemCouponRequest.code()))) {
            throw new CouponAlreadyUsedException(format("Coupon %s already used by %s", redeemCouponRequest.code(), redeemCouponRequest.userId()));
        }

        Optional<String> maybeCountry = geoLocationService.getCountry(httpServletRequest.getRemoteAddr());

        if (maybeCountry.isEmpty()) {
            throw new CouldNotResolveCountryException("Could not resolve requestor country.");
        } else
        {
            String country = maybeCountry.get();
            if (!coupon.getCountryCode().equalsIgnoreCase(country)) {
                throw new CountryNotEligibleException(format("Country %s not eligible for coupon %s", country, coupon.getCode()));
            }
        }

        int updateCount = couponRepository.incrementUsedCountIfAllowed(normalize(redeemCouponRequest.code()));

        if (updateCount == 0) {
            throw new CouponLimitExceededException("Coupon usage limit exceeded.");
        }
        CouponRedemption couponRedemption = CouponRedemption.builder().couponId(coupon.getId()).userId(redeemCouponRequest.userId()).redeemedAt(Instant.now()).ipAddress(httpServletRequest.getRemoteAddr()).build();
        redemptionRepository.save(couponRedemption);

    }
}
