package com.meituan.userservice.service;

import com.meituan.userservice.entity.Coupon;
import com.meituan.userservice.entity.User;
import com.meituan.userservice.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CouponService {

    private final CouponRepository couponRepository;
    private final UserService userService;

    /**
     * 为用户发放优惠券
     */
    public Coupon issueCoupon(Long userId, String title, String description, 
                            Coupon.CouponType type, BigDecimal amount, 
                            BigDecimal discount, BigDecimal minAmount,
                            LocalDateTime endTime) {
        
        log.info("为用户发放优惠券: userId={}, title={}", userId, title);
        
        User user = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Coupon coupon = new Coupon();
        coupon.setCouponCode(generateCouponCode());
        coupon.setTitle(title);
        coupon.setDescription(description);
        coupon.setType(type);
        coupon.setAmount(amount);
        coupon.setDiscount(discount);
        coupon.setMinAmount(minAmount);
        coupon.setUser(user);
        coupon.setStartTime(LocalDateTime.now());
        coupon.setEndTime(endTime);

        // 更新用户优惠券数量
        user.setCouponCount(user.getCouponCount() + 1);

        return couponRepository.save(coupon);
    }

    /**
     * 根据代码获取优惠券
     */
    public Optional<Coupon> getCouponByCode(String couponCode) {
        return couponRepository.findByCouponCode(couponCode);
    }

    /**
     * 获取用户可用优惠券列表
     */
    @Transactional(readOnly = true)
    public List<Coupon> getAvailableCoupons(Long userId) {
        return couponRepository.findAvailableCouponsByUser(userId, LocalDateTime.now());
    }

    /**
     * 使用优惠券
     */
    public boolean useCoupon(String couponCode, String usedFor) {
        log.info("使用优惠券: couponCode={}, usedFor={}", couponCode, usedFor);
        
        Coupon coupon = couponRepository.findByCouponCode(couponCode)
                .orElseThrow(() -> new RuntimeException("优惠券不存在"));

        if (coupon.getStatus() != Coupon.CouponStatus.ACTIVE) {
            throw new RuntimeException("优惠券不可用");
        }

        if (LocalDateTime.now().isAfter(coupon.getEndTime())) {
            throw new RuntimeException("优惠券已过期");
        }

        if (LocalDateTime.now().isBefore(coupon.getStartTime())) {
            throw new RuntimeException("优惠券尚未开始");
        }

        coupon.setStatus(Coupon.CouponStatus.USED);
        coupon.setUsedAt(LocalDateTime.now());
        coupon.setUsedFor(usedFor);

        couponRepository.save(coupon);
        return true;
    }

    /**
     * 计算优惠券优惠金额
     */
    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal orderAmount) {
        if (coupon.getStatus() != Coupon.CouponStatus.ACTIVE) {
            return BigDecimal.ZERO;
        }

        if (orderAmount.compareTo(coupon.getMinAmount()) < 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        switch (coupon.getType()) {
            case AMOUNT:
                discountAmount = coupon.getAmount();
                break;
            case PERCENT:
                discountAmount = orderAmount.multiply(coupon.getDiscount());
                break;
            case FREE_SHIP:
                discountAmount = new BigDecimal("5.00"); // 免邮费默认为5元
                break;
        }

        return discountAmount;
    }

    /**
     * 生成优惠券代码
     */
    private String generateCouponCode() {
        return "COUPON" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * 定时任务：清理过期优惠券
     */
    @Scheduled(cron = "0 0 0 * * ?") // 每天凌晨执行
    public void cleanupExpiredCoupons() {
        log.info("开始清理过期优惠券");
        
        List<Coupon> expiredCoupons = couponRepository.findExpiredCoupons(LocalDateTime.now());
        for (Coupon coupon : expiredCoupons) {
            if (coupon.getStatus() == Coupon.CouponStatus.ACTIVE) {
                coupon.setStatus(Coupon.CouponStatus.EXPIRED);
                couponRepository.save(coupon);
            }
        }
        
        log.info("清理完成，共处理{}个过期优惠券", expiredCoupons.size());
    }
}