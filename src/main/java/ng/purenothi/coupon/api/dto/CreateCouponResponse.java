package ng.purenothi.coupon.api.dto;

import com.neovisionaries.i18n.CountryCode;

import java.time.Instant;
import java.util.UUID;

public record CreateCouponResponse(UUID id, String code, Instant createdAt, int maxUses, int usedCount,
                                   CountryCode countryCode) {
}
