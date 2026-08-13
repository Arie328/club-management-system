package com.mana.club.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mana.club.dto.LoginRequest;
import com.mana.club.dto.RegisterRequest;
import com.mana.club.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {
    Map<String, Object> login(LoginRequest request);
    User register(RegisterRequest request);
    User getByUserId(String userId);
}
