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
@Table(name = "purchase_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String orderNo;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String productId;     // 猫粮产品ID
    private String productName;   // 猫粮产品名称
    private String productType;   // 猫粮类型
    private Integer quantity;     // 购买数量
    private BigDecimal unitPrice; // 单价
    private BigDecimal totalAmount; // 总金额
    private BigDecimal discountAmount; // 优惠金额
    private BigDecimal finalAmount;    // 实付金额

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    private String paymentNo;
    private LocalDateTime paidAt;

    private String stationId;     // 猫粮站点ID
    private String stationName;   // 站点名称
    private String stationAddress; // 站点地址

    private String qrCode;        // 扫码二维码信息

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum OrderStatus {
        PENDING,    // 待支付
        PAID,       // 已支付
        COMPLETED,  // 已完成(出粮)
        CANCELLED,  // 已取消
        REFUNDED    // 已退款
    }

    public enum PaymentMethod {
        WECHAT, ALIPAY, CREDIT_CARD
    }
}