package com.example.shortlink.service;

import com.example.shortlink.dto.CreateShortLinkRequest;
import com.example.shortlink.dto.CreateShortLinkResponse;
import com.example.shortlink.entity.ShortLink;
import com.example.shortlink.mapper.ShortLinkMapper;
import com.example.shortlink.utils.ShortCodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ShortLinkService {

    @Autowired
    private ShortLinkMapper shortLinkMapper;

    @Autowired
    private ShortCodeGenerator shortCodeGenerator;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ClickLogService clickLogService;

    @Autowired
    private HttpServletRequest request;

    // 缓存 key 前缀
    private static final String CACHE_KEY_PREFIX = "shortlink:";
    // 缓存过期时间（小时）
    private static final long CACHE_EXPIRE_HOURS = 24;

    /**
     * 创建短链
     */
    public CreateShortLinkResponse createShortLink(CreateShortLinkRequest request, Long userId) {
        String code;
        do {
            code = shortCodeGenerator.generate();
        } while (shortLinkMapper.findByCode(code) != null);

        ShortLink shortLink = new ShortLink();
        shortLink.setCode(code);
        shortLink.setOriginalUrl(request.getOriginalUrl());
        shortLink.setUserId(userId);
        shortLink.setTitle(request.getTitle());
        shortLink.setClickCount(0L);
        shortLink.setExpireTime(request.getExpireTime());
        shortLink.setStatus(1);

        shortLinkMapper.insert(shortLink);

        // 创建后立即写入缓存
        redisTemplate.opsForValue().set(
                CACHE_KEY_PREFIX + code,
                request.getOriginalUrl(),
                CACHE_EXPIRE_HOURS,
                TimeUnit.HOURS
        );

        CreateShortLinkResponse response = new CreateShortLinkResponse();
        response.setCode(code);
        response.setShortUrl("http://localhost:8080/" + code);
        response.setOriginalUrl(request.getOriginalUrl());
        response.setTitle(request.getTitle());

        return response;
    }

    /**
     * 根据短码获取原始链接（带缓存 + 记录日志）
     */
    public String getOriginalUrlAndIncrementCount(String code) {
        String cacheKey = CACHE_KEY_PREFIX + code;

        // 1. 先从 Redis 缓存查询
        String originalUrl = redisTemplate.opsForValue().get(cacheKey);

        // 2. 如果缓存命中
        if (originalUrl != null) {
            // 检查是否过期
            ShortLink shortLink = shortLinkMapper.findByCode(code);
            if (shortLink != null && shortLink.getExpireTime() != null && shortLink.getExpireTime().isBefore(LocalDateTime.now())) {
                // 短链接已过期，删除缓存并返回null
                redisTemplate.delete(cacheKey);
                return null;
            }
            // 异步记录日志（这里先同步记录，后续可优化）
            recordClickLog(code);
            return originalUrl;
        }

        // 3. 缓存未命中，查询数据库
        ShortLink shortLink = shortLinkMapper.findByCode(code);
        if (shortLink == null) {
            return null;
        }

        // 检查是否过期
        if (shortLink.getExpireTime() != null) {
            LocalDateTime now = LocalDateTime.now();
            if (shortLink.getExpireTime().isBefore(now)) {
                // 短链接已过期，删除缓存并返回null
                redisTemplate.delete(cacheKey);
                return null;
            }
        }

        originalUrl = shortLink.getOriginalUrl();

        // 4. 写入缓存，设置与短链接过期时间一致的缓存时间
        if (shortLink.getExpireTime() != null) {
            long expireSeconds = ChronoUnit.SECONDS.between(LocalDateTime.now(), shortLink.getExpireTime());
            if (expireSeconds > 0) {
                redisTemplate.opsForValue().set(cacheKey, originalUrl, expireSeconds, TimeUnit.SECONDS);
            }
        } else {
            // 无过期时间，使用默认缓存时间
            redisTemplate.opsForValue().set(cacheKey, originalUrl, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        }

        // 5. 增加访问次数
        shortLinkMapper.incrementClickCount(shortLink.getId());

        // 6. 记录访问日志
        recordClickLog(code);

        return originalUrl;
    }

    /**
     * 记录访问日志
     */
    @org.springframework.scheduling.annotation.Async
    private void recordClickLog(String code) {
        try {
            // 查询短链 ID
            ShortLink shortLink = shortLinkMapper.findByCode(code);
            if (shortLink == null) return;

            // 获取请求信息
            String ip = getClientIp();
            String userAgent = request.getHeader("User-Agent");
            String referer = request.getHeader("Referer");

            // 保存日志
            clickLogService.logClick(shortLink.getId(), code, ip, userAgent, referer);
        } catch (Exception e) {
            // 日志记录失败不影响主流程
            System.err.println("记录访问日志失败: " + e.getMessage());
        }
    }

    /**
     * 获取客户端真实 IP
     */
    private String getClientIp() {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果有多级代理，取第一个 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 删除缓存（当短链被修改或删除时调用）
     */
    public void deleteCache(String code) {
        redisTemplate.delete(CACHE_KEY_PREFIX + code);
    }

    /**
     * 获取某个用户的所有短链
     */
    public List<ShortLink> getUserShortLinks(Long userId) {
        return shortLinkMapper.findByUserId(userId);
    }
}