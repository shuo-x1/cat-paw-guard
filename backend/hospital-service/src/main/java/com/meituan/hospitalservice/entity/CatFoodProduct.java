package com.meituan.hospitalservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cat_food_products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CatFoodProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String productCode;     // 产品编码

    @Column(nullable = false)
    private String name;            // 产品名称

    private String description;     // 产品描述

    @Enumerated(EnumType.STRING)
    private ProductType type;       // 产品类型

    @Enumerated(EnumType.STRING)
    private AgeGroup ageGroup;      // 适用年龄

    @Enumerated(EnumType.STRING)
    private HealthCondition healthCondition; // 健康状况

    private BigDecimal price;       // 价格
    private Integer stockQuantity;  // 库存数量
    private Integer minStockLevel;  // 最低库存警戒线

    private String brand;           // 品牌
    private String manufacturer;    // 生产厂家
    private String ingredients;     // 主要成分
    private String nutritionInfo;   // 营养信息

    @Enumerated(EnumType.STRING)
    private ProductStatus status = ProductStatus.ACTIVE;

    private String imageUrl;        // 产品图片
    private String qrCode;          // 二维码信息

    private Long createdBy;         // 创建人（医护ID）
    private String stationId;       // 所属站点

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum ProductType {
        DRY_FOOD,       // 干猫粮
        WET_FOOD,       // 湿猫粮
        TREATS,         // 零食
        SUPPLEMENTS     // 营养补充品
    }

    public enum AgeGroup {
        KITTEN,         // 幼猫
        ADULT,          // 成猫
        SENIOR,         // 老猫
        ALL_AGES        // 全年龄段
    }

    public enum HealthCondition {
        GENERAL,        // 通用
        WEIGHT_CONTROL, // 控制体重
        HAIRBALL_CONTROL, // 化毛
        DENTAL_CARE,    // 口腔护理
        URINARY_HEALTH  // 泌尿健康
    }

    public enum ProductStatus {
        ACTIVE,         // 在售
        DISCONTINUED,   // 下架
        OUT_OF_STOCK    // 缺货
    }
}