package ng.purenothi.coupon.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Data
public class Coupon {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;
    private String code;
    private String normalizedCode;
    private Instant createdAt;
    private Integer maxUses;
    private Integer usedCount;
    private String countryCode;

}

