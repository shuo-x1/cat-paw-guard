package com.meituan.userservice.repository;

import com.meituan.userservice.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    
    /**
     * 根据用户ID查找优惠券
     */
    List<Coupon> findByUserId(Long userId);
    
    /**
     * 根据优惠券代码查找优惠券
     */
    Optional<Coupon> findByCouponCode(String couponCode);
    
    /**
     * 查找用户可用的优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE c.user.id = :userId AND c.status = 'ACTIVE' " +
           "AND c.startTime <= :now AND c.endTime >= :now")
    List<Coupon> findAvailableCouponsByUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);
    
    /**
     * 查找过期的优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE c.status = 'ACTIVE' AND c.endTime < :now")
    List<Coupon> findExpiredCoupons(@Param("now") LocalDateTime now);
    
    /**
     * 统计用户的优惠券数量
     */
    long countByUserIdAndStatus(Long userId, Coupon.CouponStatus status);
}