package com.meituan.userservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String couponCode;

    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private CouponType type;

    private BigDecimal amount; // 优惠金额
    private BigDecimal discount; // 折扣(如0.9表示9折)
    private BigDecimal minAmount; // 最低消费金额

    @Enumerated(EnumType.STRING)
    private CouponStatus status = CouponStatus.ACTIVE;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDateTime usedAt;
    private String usedFor; // 使用用途

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum CouponType {
        AMOUNT,    // 满减券
        PERCENT,   // 折扣券
        FREE_SHIP  // 免邮券
    }

    public enum CouponStatus {
        ACTIVE, USED, EXPIRED, DISABLED
    }
}