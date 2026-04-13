package com.example.shortlink.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClickLog {
    private Long id;
    private Long shortLinkId;
    private String code;
    private String ip;
    private String userAgent;
    private String referer;
    private LocalDateTime createTime;
}