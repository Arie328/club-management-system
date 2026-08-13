package com.mana.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mana.club.config.JwtUtil;
import com.mana.club.dto.LoginRequest;
import com.mana.club.dto.RegisterRequest;
import com.mana.club.entity.User;
import com.mana.club.mapper.UserMapper;
import com.mana.club.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    @Override
    public Map<String, Object> login(LoginRequest request) {
        User user = getByUsername(request.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new RuntimeException("账号已被停用");
        }
        
        String token = jwtUtil.generateToken(user.getUserId(), user.getRole());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }
    
    @Override
    public User register(RegisterRequest request) {
        Long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUserId, request.getUserId())
                .or()
                .eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new RuntimeException("学号或用户名已存在");
        }
        
        User user = new User();
        user.setUserId(request.getUserId());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setCollege(request.getCollege());
        user.setRole(request.getRole());
        user.setPhone(request.getPhone());
        user.setStatus("ACTIVE");
        
        this.save(user);
        return user;
    }
    
    @Override
    public User getByUserId(String userId) {
        return this.getById(userId);
    }
    
    private User getByUsername(String username) {
        return this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
    }
}
