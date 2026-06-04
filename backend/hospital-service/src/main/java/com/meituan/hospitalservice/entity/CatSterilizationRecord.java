package com.meituan.hospitalservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "cat_sterilization_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CatSterilizationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String recordNo;        // 记录编号

    private String catName;         // 猫咪名字
    private String catId;           // 猫咪编号/识别号
    
    @Enumerated(EnumType.STRING)
    private CatGender gender;       // 性别
    
    private Double weight;          // 体重
    private Integer age;            // 年龄(月)
    private String breed;           // 品种
    private String color;           // 毛色

    private String ownerId;         // 主人ID
    private String ownerName;       // 主人姓名
    private String ownerPhone;      // 主人电话

    @Enumerated(EnumType.STRING)
    private SterilizationType sterilizationType; // 绝育类型

    private Long surgeonId;         // 手术医生ID
    private String surgeonName;     // 手术医生姓名

    private LocalDateTime surgeryDate; // 手术日期
    private String surgeryNotes;    // 手术备注

    @Enumerated(EnumType.STRING)
    private RecoveryStatus recoveryStatus; // 恢复状态

    private LocalDate followUpDate; // 复查日期
    private String followUpNotes;   // 复查记录

    @Enumerated(EnumType.STRING)
    private RecordStatus status = RecordStatus.ACTIVE;

    private String stationId;       // 所属站点
    private Long createdBy;         // 创建人

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum CatGender {
        MALE, FEMALE
    }

    public enum SterilizationType {
        SPAY,   // 母猫绝育
        NEUTER  // 公猫绝育
    }

    public enum RecoveryStatus {
        PRE_SURGERY,    // 术前
        IN_SURGERY,     // 术中
        POST_SURGERY,   // 术后
        RECOVERING,     // 恢复中
        RECOVERED       // 已恢复
    }

    public enum RecordStatus {
        ACTIVE,         // 正常
        ARCHIVED,       // 已归档
        DELETED         // 已删除
    }
}