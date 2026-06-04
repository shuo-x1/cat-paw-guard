package com.meituan.adminservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_admins")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemAdmin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String adminId;  // 管理员ID

    @NotBlank
    private String name;

    @Email
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String password;

    private String phone;

    @Enumerated(EnumType.STRING)
    private AdminRole role;

    @Enumerated(EnumType.STRING)
    private AdminStatus status = AdminStatus.ACTIVE;

    private String department;
    private String position;
    private String avatar;

    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    @Column(name = "last_login_ip")
    private String lastLoginIp;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum AdminRole {
        SUPER_ADMIN,    // 超级管理员
        SYSTEM_ADMIN,   // 系统管理员
        DATA_ADMIN,     // 数据管理员
        AUDIT_ADMIN     // 审计管理员
    }

    public enum AdminStatus {
        ACTIVE,    // 激活
        INACTIVE,  // 非活跃
        SUSPENDED, // 暂停
        DELETED    // 已删除
    }
}