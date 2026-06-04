package com.meituan.hospitalservice.controller;

import com.meituan.hospitalservice.entity.HospitalStaff;
import com.meituan.hospitalservice.service.HospitalStaffService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/hospital/staff")
@RequiredArgsConstructor
@Slf4j
public class HospitalStaffController {

    private final HospitalStaffService staffService;

    /**
     * 医护注册
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            HospitalStaff staff = staffService.registerStaff(
                    request.getStaffId(),
                    request.getName(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getPhone(),
                    HospitalStaff.StaffRole.valueOf(request.getRole()),
                    request.getDepartment(),
                    request.getPosition()
            );
            return ResponseEntity.ok(new ApiResponse(true, "注册成功", staff));
        } catch (Exception e) {
            log.error("医护注册失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 医护登录
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            HospitalStaff staff = staffService.authenticateStaff(request.getIdentifier(), request.getPassword());
            return ResponseEntity.ok(new ApiResponse(true, "登录成功", staff));
        } catch (Exception e) {
            log.error("医护登录失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 获取医护信息
     */
    @GetMapping("/{staffId}")
    public ResponseEntity<?> getStaffInfo(@PathVariable Long staffId) {
        try {
            return staffService.getStaffById(staffId)
                    .map(staff -> ResponseEntity.ok(new ApiResponse(true, "获取成功", staff)))
                    .orElse(ResponseEntity.badRequest().body(new ApiResponse(false, "医护用户不存在", null)));
        } catch (Exception e) {
            log.error("获取医护信息失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 更新医护信息
     */
    @PutMapping("/{staffId}")
    public ResponseEntity<?> updateStaffInfo(@PathVariable Long staffId, @Valid @RequestBody UpdateStaffRequest request) {
        try {
            HospitalStaff staff = staffService.updateStaffInfo(
                    staffId,
                    request.getName(),
                    request.getPhone(),
                    request.getDepartment(),
                    request.getPosition(),
                    request.getAvatar()
            );
            return ResponseEntity.ok(new ApiResponse(true, "更新成功", staff));
        } catch (Exception e) {
            log.error("更新医护信息失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 根据角色获取医护列表
     */
    @GetMapping("/role/{role}")
    public ResponseEntity<?> getStaffByRole(@PathVariable String role) {
        try {
            List<HospitalStaff> staffList = staffService.getStaffByRole(HospitalStaff.StaffRole.valueOf(role));
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", staffList));
        } catch (Exception e) {
            log.error("获取医护列表失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, "无效的角色类型", null));
        }
    }

    // Request DTOs
    public static class RegisterRequest {
        private String staffId;
        private String name;
        private String email;
        private String password;
        private String phone;
        private String role;
        private String department;
        private String position;
        
        // getters and setters
        public String getStaffId() { return staffId; }
        public void setStaffId(String staffId) { this.staffId = staffId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }
    }

    public static class LoginRequest {
        private String identifier;
        private String password;
        
        // getters and setters
        public String getIdentifier() { return identifier; }
        public void setIdentifier(String identifier) { this.identifier = identifier; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class UpdateStaffRequest {
        private String name;
        private String phone;
        private String department;
        private String position;
        private String avatar;
        
        // getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }
        public String getAvatar() { return avatar; }
        public void setAvatar(String avatar) { this.avatar = avatar; }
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