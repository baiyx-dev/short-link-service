package com.example.shortlink.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;   // 用户名
    private String password;   // 密码
    private String email;      // 邮箱（可选）
}