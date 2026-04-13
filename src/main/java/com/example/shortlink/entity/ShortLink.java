package com.example.shortlink.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ShortLink {
    private Long id;
    private String code;
    private String originalUrl;
    private Long userId;
    private String title;
    private Long clickCount;
    private LocalDateTime expireTime;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}