package com.meituan.userservice.service;

import com.meituan.userservice.entity.Coupon;
import com.meituan.userservice.entity.PurchaseOrder;
import com.meituan.userservice.entity.User;
import com.meituan.userservice.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public class PurchaseService {

    private final PurchaseOrderRepository orderRepository;
    private final UserService userService;
    private final CouponService couponService;

    /**
     * 创建购买订单
     */
    public PurchaseOrder createOrder(Long userId, String productId, String productName,
                                    String productType, Integer quantity, BigDecimal unitPrice,
                                    String stationId, String stationName, String stationAddress,
                                    String qrCode, String couponCode) {
        
        log.info("创建购买订单: userId={}, productId={}, stationId={}", userId, productId, stationId);
        
        User user = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 计算基础金额
        BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal discountAmount = BigDecimal.ZERO;
        
        // 处理优惠券
        if (couponCode != null && !couponCode.isEmpty()) {
            Optional<Coupon> couponOpt = couponService.getCouponByCode(couponCode);
            if (couponOpt.isPresent()) {
                Coupon coupon = couponOpt.get();
                discountAmount = couponService.calculateDiscount(coupon, totalAmount);
            }
        }
        
        BigDecimal finalAmount = totalAmount.subtract(discountAmount);

        PurchaseOrder order = new PurchaseOrder();
        order.setOrderNo(generateOrderNo());
        order.setUser(user);
        order.setProductId(productId);
        order.setProductName(productName);
        order.setProductType(productType);
        order.setQuantity(quantity);
        order.setUnitPrice(unitPrice);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setFinalAmount(finalAmount);
        order.setStationId(stationId);
        order.setStationName(stationName);
        order.setStationAddress(stationAddress);
        order.setQrCode(qrCode);
        order.setStatus(PurchaseOrder.OrderStatus.PENDING);

        return orderRepository.save(order);
    }

    /**
     * 处理支付
     */
    public PurchaseOrder processPayment(String orderNo, PurchaseOrder.PaymentMethod paymentMethod, String paymentNo) {
        log.info("处理支付: orderNo={}, paymentMethod={}", orderNo, paymentMethod);
        
        PurchaseOrder order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getStatus() != PurchaseOrder.OrderStatus.PENDING) {
            throw new RuntimeException("订单状态不正确");
        }

        order.setStatus(PurchaseOrder.OrderStatus.PAID);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentNo(paymentNo);
        order.setPaidAt(LocalDateTime.now());

        // 更新用户购买统计
        userService.updateUserPurchaseStats(order.getUser().getId(), order.getFinalAmount().doubleValue());
        
        // 使用优惠券
        if (order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            // 这里需要重新查询获取订单信息来确定用了哪个优惠券
            // 实际业务中应该在订单创建时保存优惠券信息
        }

        return orderRepository.save(order);
    }

    /**
     * 完成订单（站点出粮）
     */
    public PurchaseOrder completeOrder(String orderNo) {
        log.info("完成订单: orderNo={}", orderNo);
        
        PurchaseOrder order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getStatus() != PurchaseOrder.OrderStatus.PAID) {
            throw new RuntimeException("订单未支付，无法完成");
        }

        order.setStatus(PurchaseOrder.OrderStatus.COMPLETED);
        
        // 根据购买金额发放优惠券
        issueCouponsForPurchase(order);

        return orderRepository.save(order);
    }

    /**
     * 根据订单号获取订单
     */
    @Transactional(readOnly = true)
    public Optional<PurchaseOrder> getOrderByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo);
    }

    /**
     * 获取用户订单列表
     */
    @Transactional(readOnly = true)
    public List<PurchaseOrder> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * 分页获取用户订单
     */
    @Transactional(readOnly = true)
    public Page<PurchaseOrder> getUserOrders(Long userId, Pageable pageable) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * 获取站点销售数据
     */
    @Transactional(readOnly = true)
    public Object[] getStationSalesStats(String stationId) {
        return orderRepository.getStationSalesStats(stationId);
    }

    /**
     * 取消订单
     */
    public PurchaseOrder cancelOrder(String orderNo, Long userId) {
        log.info("取消订单: orderNo={}", orderNo);
        
        PurchaseOrder order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权取消此订单");
        }

        if (order.getStatus() != PurchaseOrder.OrderStatus.PENDING) {
            throw new RuntimeException("只能取消待支付订单");
        }

        order.setStatus(PurchaseOrder.OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        long timestamp = System.currentTimeMillis();
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ORDER" + timestamp + uuid;
    }

    /**
     * 根据购买金额发放优惠券
     */
    private void issueCouponsForPurchase(PurchaseOrder order) {
        BigDecimal amount = order.getFinalAmount();
        
        // 购买满50元发放5元优惠券
        if (amount.compareTo(new BigDecimal("50")) >= 0) {
            couponService.issueCoupon(
                    order.getUser().getId(),
                    "满50减5优惠券",
                    "感谢您的购买，下次消费可使用",
                    Coupon.CouponType.AMOUNT,
                    new BigDecimal("5"),
                    null,
                    new BigDecimal("30"),
                    LocalDateTime.now().plusDays(30)
            );
        }
        
        // 购买满100元发放10元优惠券
        if (amount.compareTo(new BigDecimal("100")) >= 0) {
            couponService.issueCoupon(
                    order.getUser().getId(),
                    "满100减10优惠券", 
                    "感谢您的购买，下次消费可使用",
                    Coupon.CouponType.AMOUNT,
                    new BigDecimal("10"),
                    null,
                    new BigDecimal("60"),
                    LocalDateTime.now().plusDays(30)
            );
        }
    }
}