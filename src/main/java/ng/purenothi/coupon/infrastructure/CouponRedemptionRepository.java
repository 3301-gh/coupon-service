package ng.purenothi.coupon.infrastructure;

import ng.purenothi.coupon.entity.CouponRedemption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CouponRedemptionRepository extends JpaRepository<CouponRedemption, UUID> {
    @Query("""
                SELECT CASE WHEN COUNT(cr) > 0 THEN true ELSE false END
                FROM CouponRedemption cr
                WHERE cr.userId = :userId
                  AND cr.couponId = (
                      SELECT c.id
                      FROM Coupon c
                      WHERE c.normalizedCode = :normalizedCode
                  )
            """)
    boolean hasUserRedeemedCoupon(
            @Param("userId") String userId,
            @Param("normalizedCode") String codeNormalized
    );

}
