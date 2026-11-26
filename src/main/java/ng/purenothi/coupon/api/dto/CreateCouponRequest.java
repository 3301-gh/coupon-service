package ng.purenothi.coupon.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import ng.purenothi.coupon.validator.ValidCountryCode;

public record CreateCouponRequest(@NotBlank String code, @NotNull @Positive Integer maxUses,
                                  @NotBlank @ValidCountryCode String countryCode) {
}
