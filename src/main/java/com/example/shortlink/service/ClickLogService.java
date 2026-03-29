package com.example.shortlink.service;

import com.example.shortlink.entity.ClickLog;
import com.example.shortlink.mapper.ClickLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClickLogService {

    @Autowired
    private ClickLogMapper clickLogMapper;

    /**
     * 记录访问日志
     */
    public void logClick(Long shortLinkId, String code, String ip, String userAgent, String referer) {
        ClickLog log = new ClickLog();
        log.setShortLinkId(shortLinkId);
        log.setCode(code);
        log.setIp(ip);
        log.setUserAgent(userAgent);
        log.setReferer(referer);
        
        clickLogMapper.insert(log);
    }
}
