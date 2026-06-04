package com.meituan.hospitalservice.repository;

import com.meituan.hospitalservice.entity.HospitalStaff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HospitalStaffRepository extends JpaRepository<HospitalStaff, Long> {
    
    /**
     * 根据员工工号查找
     */
    Optional<HospitalStaff> findByStaffId(String staffId);
    
    /**
     * 根据邮箱查找
     */
    Optional<HospitalStaff> findByEmail(String email);
    
    /**
     * 检查工号是否已存在
     */
    boolean existsByStaffId(String staffId);
    
    /**
     * 检查邮箱是否已存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 查找激活状态的员工
     */
    @Query("SELECT s FROM HospitalStaff s WHERE (s.staffId = :identifier OR s.email = :identifier) AND s.status = 'ACTIVE'")
    Optional<HospitalStaff> findActiveStaffByIdentifier(@Param("identifier") String identifier);
    
    /**
     * 根据角色查找员工
     */
    List<HospitalStaff> findByRoleAndStatus(HospitalStaff.StaffRole role, HospitalStaff.StaffStatus status);
    
    /**
     * 根据部门查找员工
     */
    List<HospitalStaff> findByDepartmentAndStatus(String department, HospitalStaff.StaffStatus status);
}