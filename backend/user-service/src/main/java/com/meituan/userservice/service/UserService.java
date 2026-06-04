package com.meituan.userservice.service;

import com.meituan.userservice.entity.User;
import com.meituan.userservice.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 用户注册
     */
    public User registerUser(String username, String email, String password, String phone) {
        log.info("注册新用户: username={}, email={}", username, email);
        
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在: " + username);
        }
        
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("邮箱已被使用: " + email);
        }
        
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(phone);
        
        return userRepository.save(user);
    }
    
    /**
     * 用户登录验证
     */
    public User authenticateUser(String identifier, String password) {
        log.info("用户登录: identifier={}", identifier);
        
        Optional<User> userOpt = userRepository.findActiveUserByIdentifier(identifier);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("用户不存在或已被禁用");
        }
        
        User user = userOpt.get();
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        return user;
    }
    
    /**
     * 根据ID获取用户信息
     */
    @Cacheable(value = "user", key = "#userId")
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }
    
    /**
     * 更新用户信息
     */
    public User updateUser(Long userId, String realName, String phone, String avatar) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (realName != null) user.setRealName(realName);
        if (phone != null) user.setPhone(phone);
        if (avatar != null) user.setAvatar(avatar);
        
        return userRepository.save(user);
    }
    
    /**
     * 更新用户积分
     */
    public void updateUserPoints(Long userId, Integer pointsToAdd) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setPoints(user.getPoints() + pointsToAdd);
        userRepository.save(user);
    }
    
    /**
     * 更新用户购买统计
     */
    public void updateUserPurchaseStats(Long userId, Double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setTotalPurchases(user.getTotalPurchases() + 1);
        user.setTotalAmount(user.getTotalAmount() + amount);
        userRepository.save(user);
    }
}