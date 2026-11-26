package ng.purenothi.coupon.mapper;

import ng.purenothi.coupon.api.dto.CreateCouponRequest;
import ng.purenothi.coupon.api.dto.CreateCouponResponse;
import ng.purenothi.coupon.entity.Coupon;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CouponMapper {

    @Mapping(target = "id", ignore=true)
    @Mapping(target = "createdAt", expression = "java(java.time.Instant.now())")
    @Mapping(target = "normalizedCode", expression = "java(ng.purenothi.coupon.utils.CodeNormalizer.normalize(request.code()))")
    @Mapping(target = "usedCount", constant = "0")
    @Mapping(target = "countryCode", expression = "java(request.countryCode())")
    Coupon toDomain(CreateCouponRequest request);
    
    CreateCouponResponse toResponse(Coupon coupon);

}
