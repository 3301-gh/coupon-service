package ng.purenothi.coupon.api.dto;

import jakarta.validation.constraints.NotBlank;

public record RedeemCouponRequest(@NotBlank String userId, @NotBlank String code) {}
