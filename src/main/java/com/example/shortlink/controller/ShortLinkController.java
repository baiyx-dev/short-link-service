package com.example.shortlink.controller;

import com.example.shortlink.dto.CreateShortLinkRequest;
import com.example.shortlink.dto.CreateShortLinkResponse;
import com.example.shortlink.entity.ShortLink;
import com.example.shortlink.service.ShortLinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@RestController
public class ShortLinkController {

    @Autowired
    private ShortLinkService shortLinkService;

    /**
     * 1. 创建短链
     * POST /api/short-link
     * 请求体: {"originalUrl": "https://www.baidu.com", "title": "百度"}
     */
    @PostMapping("/api/short-link")
    public CreateShortLinkResponse createShortLink(@RequestBody CreateShortLinkRequest request) {
        // 临时使用固定用户ID（后续加入登录功能后改为当前登录用户）
        long userId = 2;
        return shortLinkService.createShortLink(request, userId);
    }

    /**
     * 2. 跳转
     * GET /{code}
     * 例如: http://localhost:8080/abc123
     */
    @GetMapping("/{code:[A-Za-z0-9]{6}}")
    public void redirect(@PathVariable String code, HttpServletResponse response) throws IOException {
        String originalUrl = shortLinkService.getOriginalUrlAndIncrementCount(code);
        if (originalUrl == null) {
            response.sendError(HttpStatus.NOT_FOUND.value(), "短链不存在");
        } else {
            response.sendRedirect(originalUrl);
        }
    }

    /**
     * 获取当前用户的短链列表
     * GET /api/short-links
     */
    @GetMapping("/api/short-links")
    public List<ShortLink> getUserShortLinks() {
        Long userId = 2L;  // 临时写死，后续改为从登录状态获取
        return shortLinkService.getUserShortLinks(userId);
    }
}
