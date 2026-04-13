package com.example.shortlink.dto;

import lombok.Data;

@Data
public class CreateShortLinkResponse {
    private String shortUrl;     // 完整短链地址
    private String code;         // 短码
    private String originalUrl;  // 原始链接
    private String title;        // 标题
}