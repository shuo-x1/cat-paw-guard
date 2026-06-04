package com.meituan.adminservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_permissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemPermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;        // 权限代码

    @Column(nullable = false)
    private String name;        // 权限名称

    private String description; // 权限描述

    @Enumerated(EnumType.STRING)
    private PermissionType type; // 权限类型

    private String module;      // 所属模块
    private String resource;    // 资源
    private String action;      // 操作

    @Enumerated(EnumType.STRING)
    private PermissionStatus status = PermissionStatus.ACTIVE;

    private Long parentId;      // 父权限ID
    private Integer sortOrder;  // 排序

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum PermissionType {
        MENU,     // 菜单权限
        BUTTON,   // 按钮权限
        API,      // API权限
        DATA      // 数据权限
    }

    public enum PermissionStatus {
        ACTIVE,   // 激活
        DISABLED  // 禁用
    }
}