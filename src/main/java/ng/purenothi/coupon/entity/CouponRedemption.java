package ng.purenothi.coupon.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponRedemption {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;
    private UUID couponId;
    private String userId;
    private Instant redeemedAt;
    private String ipAddress;
}
