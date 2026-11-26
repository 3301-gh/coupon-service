package ng.purenothi.coupon.infrastructure;

import ng.purenothi.coupon.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, UUID> {

    Optional<Coupon> getByNormalizedCode(@Param("normalizedCode") String normalizedCode);

    @Modifying
    @Query("UPDATE Coupon c SET c.usedCount = c.usedCount + 1 WHERE c.normalizedCode = :normalizedCode AND c.usedCount < c.maxUses")
    int incrementUsedCountIfAllowed(@Param("normalizedCode") String normalizedCode);
}
