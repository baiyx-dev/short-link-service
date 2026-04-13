package com.example.shortlink.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateShortLinkRequest {
    private String originalUrl;  // 原始长链接
    private String title;        // 标题（可选）
    private LocalDateTime expireTime;  // 过期时间（可选）
}