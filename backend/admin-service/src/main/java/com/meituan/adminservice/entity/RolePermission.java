package com.meituan.adminservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "role_permissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private AdminRole role;     // 角色

    private Long permissionId;  // 权限ID

    private String serviceScope; // 服务范围

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime assignedAt;

    private Long assignedBy;    // 分配人ID

    public enum AdminRole {
        SUPER_ADMIN,    // 超级管理员
        SYSTEM_ADMIN,   // 系统管理员
        DATA_ADMIN,     // 数据管理员
        AUDIT_ADMIN     // 审计管理员
    }
}