package com.meituan.userservice.controller;

import com.meituan.userservice.entity.PurchaseOrder;
import com.meituan.userservice.service.PurchaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/purchase")
@RequiredArgsConstructor
@Slf4j
public class PurchaseController {

    private final PurchaseService purchaseService;

    /**
     * 创建订单
     */
    @PostMapping("/order")
    public ResponseEntity<?> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        try {
            PurchaseOrder order = purchaseService.createOrder(
                    request.getUserId(),
                    request.getProductId(),
                    request.getProductName(),
                    request.getProductType(),
                    request.getQuantity(),
                    request.getUnitPrice(),
                    request.getStationId(),
                    request.getStationName(),
                    request.getStationAddress(),
                    request.getQrCode(),
                    request.getCouponCode()
            );
            return ResponseEntity.ok(new ApiResponse(true, "订单创建成功", order));
        } catch (Exception e) {
            log.error("创建订单失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay")
    public ResponseEntity<?> payOrder(@Valid @RequestBody PayOrderRequest request) {
        try {
            PurchaseOrder order = purchaseService.processPayment(
                    request.getOrderNo(),
                    PurchaseOrder.PaymentMethod.valueOf(request.getPaymentMethod()),
                    request.getPaymentNo()
            );
            return ResponseEntity.ok(new ApiResponse(true, "支付成功", order));
        } catch (Exception e) {
            log.error("支付失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 完成订单（站点出粮）
     */
    @PutMapping("/order/{orderNo}/complete")
    public ResponseEntity<?> completeOrder(@PathVariable String orderNo) {
        try {
            PurchaseOrder order = purchaseService.completeOrder(orderNo);
            return ResponseEntity.ok(new ApiResponse(true, "订单已完成", order));
        } catch (Exception e) {
            log.error("完成订单失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 取消订单
     */
    @PutMapping("/order/{orderNo}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable String orderNo, @RequestParam Long userId) {
        try {
            PurchaseOrder order = purchaseService.cancelOrder(orderNo, userId);
            return ResponseEntity.ok(new ApiResponse(true, "订单已取消", order));
        } catch (Exception e) {
            log.error("取消订单失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/order/{orderNo}")
    public ResponseEntity<?> getOrder(@PathVariable String orderNo) {
        try {
            return purchaseService.getOrderByOrderNo(orderNo)
                    .map(order -> ResponseEntity.ok(new ApiResponse(true, "获取成功", order)))
                    .orElse(ResponseEntity.badRequest().body(new ApiResponse(false, "订单不存在", null)));
        } catch (Exception e) {
            log.error("获取订单详情失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 获取用户订单列表
     */
    @GetMapping("/orders")
    public ResponseEntity<?> getUserOrders(@RequestParam Long userId, 
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<PurchaseOrder> orders = purchaseService.getUserOrders(userId, pageable);
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", orders));
        } catch (Exception e) {
            log.error("获取用户订单列表失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    // Request DTOs
    public static class CreateOrderRequest {
        private Long userId;
        private String productId;
        private String productName;
        private String productType;
        private Integer quantity;
        private BigDecimal unitPrice;
        private String stationId;
        private String stationName;
        private String stationAddress;
        private String qrCode;
        private String couponCode;
        
        // getters and setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public String getProductType() { return productType; }
        public void setProductType(String productType) { this.productType = productType; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public String getStationId() { return stationId; }
        public void setStationId(String stationId) { this.stationId = stationId; }
        public String getStationName() { return stationName; }
        public void setStationName(String stationName) { this.stationName = stationName; }
        public String getStationAddress() { return stationAddress; }
        public void setStationAddress(String stationAddress) { this.stationAddress = stationAddress; }
        public String getQrCode() { return qrCode; }
        public void setQrCode(String qrCode) { this.qrCode = qrCode; }
        public String getCouponCode() { return couponCode; }
        public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    }

    public static class PayOrderRequest {
        private String orderNo;
        private String paymentMethod;
        private String paymentNo;
        
        // getters and setters
        public String getOrderNo() { return orderNo; }
        public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
        public String getPaymentNo() { return paymentNo; }
        public void setPaymentNo(String paymentNo) { this.paymentNo = paymentNo; }
    }

    // Response DTO
    public static class ApiResponse {
        private boolean success;
        private String message;
        private Object data;
        
        public ApiResponse(boolean success, String message, Object data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
        
        // getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }
}