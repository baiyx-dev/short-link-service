package com.example.shortlink.service;

import com.example.shortlink.dto.LoginRequest;
import com.example.shortlink.dto.RegisterRequest;
import com.example.shortlink.entity.User;
import com.example.shortlink.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 用户注册
     * @return true=注册成功，false=用户名已存在
     */
    public boolean register(RegisterRequest request) {
        // 1. 检查用户名是否已存在
        User existingUser = userMapper.findByUsername(request.getUsername());
        if (existingUser != null) {
            return false;  // 用户名已存在
        }

        // 2. 创建新用户（注意：生产环境密码需要加密，这里先存明文）
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());  // TODO: 后续改为加密存储
        user.setEmail(request.getEmail());

        // 3. 保存到数据库
        userMapper.insert(user);
        return true;
    }

    /**
     * 用户登录
     * @return 登录成功返回用户信息，失败返回null
     */
    public User login(LoginRequest request) {
        // 1. 根据用户名查询用户
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            return null;  // 用户不存在
        }

        // 2. 验证密码（TODO: 后续改为加密比对）
        if (user.getPassword().equals(request.getPassword())) {
            return user;
        }

        return null;  // 密码错误
    }
}