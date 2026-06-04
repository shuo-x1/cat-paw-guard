package com.meituan.userservice.controller;

import com.meituan.userservice.entity.Coupon;
import com.meituan.userservice.service.CouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/coupon")
@RequiredArgsConstructor
@Slf4j
public class CouponController {

    private final CouponService couponService;

    /**
     * 获取用户可用优惠券列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserCoupons(@PathVariable Long userId) {
        try {
            List<Coupon> coupons = couponService.getAvailableCoupons(userId);
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", coupons));
        } catch (Exception e) {
            log.error("获取用户优惠券失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 使用优惠券
     */
    @PostMapping("/use")
    public ResponseEntity<?> useCoupon(@Valid @RequestBody UseCouponRequest request) {
        try {
            boolean success = couponService.useCoupon(request.getCouponCode(), request.getUsedFor());
            return ResponseEntity.ok(new ApiResponse(success, "优惠券使用" + (success ? "成功" : "失败"), null));
        } catch (Exception e) {
            log.error("使用优惠券失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 验证优惠券
     */
    @GetMapping("/validate")
    public ResponseEntity<?> validateCoupon(@RequestParam String couponCode) {
        try {
            return couponService.getCouponByCode(couponCode)
                    .map(coupon -> ResponseEntity.ok(new ApiResponse(true, "优惠券有效", coupon)))
                    .orElse(ResponseEntity.badRequest().body(new ApiResponse(false, "优惠券不存在", null)));
        } catch (Exception e) {
            log.error("验证优惠券失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    // Request DTOs
    public static class UseCouponRequest {
        private String couponCode;
        private String usedFor;
        
        // getters and setters
        public String getCouponCode() { return couponCode; }
        public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
        public String getUsedFor() { return usedFor; }
        public void setUsedFor(String usedFor) { this.usedFor = usedFor; }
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