package com.meituan.adminservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_statistics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemStatistics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate statDate; // 统计日期

    @Enumerated(EnumType.STRING)
    private StatType statType;  // 统计类型

    @Column(nullable = false)
    private String stationId;   // 站点ID

    private String stationName; // 站点名称

    // 基础用户数据
    private Integer totalUsers;        // 总用户数
    private Integer newUsers;          // 新增用户数
    private Integer activeUsers;       // 活跃用户数

    // 销售数据
    private Integer totalOrders;       // 总订单数
    private Integer newOrders;         // 新增订单数
    private BigDecimal totalRevenue;   // 总营收
    private BigDecimal dailyRevenue;   // 日营收

    // 猫粮产品数据
    private Integer totalProducts;     // 总产品数
    private Integer lowStockProducts;  // 低库存产品数
    private Integer soldProducts;      // 已售产品数

    // 医护数据
    private Integer totalStaff;        // 总医护人数
    private Integer activeStaff;       // 活跃医护人数
    private Integer sterilizationRecords; // 绝育记录数

    // 优惠券数据
    private Integer totalCoupons;      // 总优惠券数
    private Integer usedCoupons;       // 已使用优惠券数

    private String additionalData;     // 额外数据（JSON格式）

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum StatType {
        DAILY,      // 日统计
        WEEKLY,     // 周统计
        MONTHLY,    // 月统计
        YEARLY      // 年统计
    }
}