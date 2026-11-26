package ng.purenothi.coupon.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ng.purenothi.coupon.api.dto.CreateCouponRequest;
import ng.purenothi.coupon.api.dto.CreateCouponResponse;
import ng.purenothi.coupon.api.dto.RedeemCouponRequest;
import ng.purenothi.coupon.service.CouponService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@Slf4j
public class CouponController {

    private final CouponService couponService;

    @PostMapping("/api/v1/coupons")
    public CreateCouponResponse create(@Valid @RequestBody CreateCouponRequest createCouponRequest) {
        log.trace("entered coupon creation: {}", createCouponRequest);
        return couponService.create(createCouponRequest);
    }

    @PostMapping("api/v1/coupons/redeem")
    public void redeem(@Valid @RequestBody RedeemCouponRequest redeemCouponRequest, HttpServletRequest httpServletRequest) {
        log.trace("entered coupon redemption: {}", redeemCouponRequest);
        couponService.redeem(redeemCouponRequest, httpServletRequest);
    }

}
