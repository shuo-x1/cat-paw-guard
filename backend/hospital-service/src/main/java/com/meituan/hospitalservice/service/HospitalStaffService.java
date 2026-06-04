package com.meituan.hospitalservice.service;

import com.meituan.hospitalservice.entity.HospitalStaff;
import com.meituan.hospitalservice.repository.HospitalStaffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class HospitalStaffService {
    
    private final HospitalStaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 医护注册
     */
    public HospitalStaff registerStaff(String staffId, String name, String email, 
                                     String password, String phone, HospitalStaff.StaffRole role,
                                     String department, String position) {
        log.info("注册医护人员: staffId={}, name={}", staffId, name);
        
        if (staffRepository.existsByStaffId(staffId)) {
            throw new RuntimeException("员工工号已存在: " + staffId);
        }
        
        if (staffRepository.existsByEmail(email)) {
            throw new RuntimeException("邮箱已被使用: " + email);
        }
        
        HospitalStaff staff = new HospitalStaff();
        staff.setStaffId(staffId);
        staff.setName(name);
        staff.setEmail(email);
        staff.setPassword(passwordEncoder.encode(password));
        staff.setPhone(phone);
        staff.setRole(role);
        staff.setDepartment(department);
        staff.setPosition(position);
        
        return staffRepository.save(staff);
    }
    
    /**
     * 医护登录验证
     */
    public HospitalStaff authenticateStaff(String identifier, String password) {
        log.info("医护登录: identifier={}", identifier);
        
        Optional<HospitalStaff> staffOpt = staffRepository.findActiveStaffByIdentifier(identifier);
        if (staffOpt.isEmpty()) {
            throw new RuntimeException("医护用户不存在或已被禁用");
        }
        
        HospitalStaff staff = staffOpt.get();
        if (!passwordEncoder.matches(password, staff.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        return staff;
    }
    
    /**
     * 根据ID获取医护信息
     */
    @Cacheable(value = "hospital_staff", key = "#staffId")
    public Optional<HospitalStaff> getStaffById(Long staffId) {
        return staffRepository.findById(staffId);
    }
    
    /**
     * 更新医护信息
     */
    public HospitalStaff updateStaffInfo(Long staffId, String name, String phone, 
                                       String department, String position, String avatar) {
        HospitalStaff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("医护用户不存在"));
        
        if (name != null) staff.setName(name);
        if (phone != null) staff.setPhone(phone);
        if (department != null) staff.setDepartment(department);
        if (position != null) staff.setPosition(position);
        if (avatar != null) staff.setAvatar(avatar);
        
        return staffRepository.save(staff);
    }
    
    /**
     * 根据角色查找医护
     */
    @Transactional(readOnly = true)
    public java.util.List<HospitalStaff> getStaffByRole(HospitalStaff.StaffRole role) {
        return staffRepository.findByRoleAndStatus(role, HospitalStaff.StaffStatus.ACTIVE);
    }
    
    /**
     * 更新医护状态
     */
    public HospitalStaff updateStaffStatus(Long staffId, HospitalStaff.StaffStatus status) {
        HospitalStaff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("医护用户不存在"));
        
        staff.setStatus(status);
        return staffRepository.save(staff);
    }
}