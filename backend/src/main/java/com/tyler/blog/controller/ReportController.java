package com.tyler.blog.controller;

import com.tyler.blog.service.tools.EmailService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(originPatterns = "*")
@RequestMapping("/api")
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    @Autowired
    private EmailService emailService;

    private static final long RATE_LIMIT_DURATION = 10 * 60 * 1000;
    private static final int MAX_REPORTS_PER_IP = 3;
    private final Map<String, ReportRecord> reportRecords = new HashMap<>();

    private static class ReportRecord {
        int count;
        long lastTime;
        ReportRecord(int count, long lastTime) {
            this.count = count;
            this.lastTime = lastTime;
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submitReport(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        try {
            String clientIp = httpRequest.getRemoteAddr();
            
            synchronized (reportRecords) {
                ReportRecord record = reportRecords.get(clientIp);
                long now = System.currentTimeMillis();
                
                if (record != null) {
                    if (now - record.lastTime < RATE_LIMIT_DURATION) {
                        if (record.count >= MAX_REPORTS_PER_IP) {
                            return ResponseEntity.badRequest().body(Map.of(
                                "code", 400,
                                "message", "您的举报过于频繁，请10分钟后再试"
                            ));
                        }
                        record.count++;
                    } else {
                        record.count = 1;
                        record.lastTime = now;
                    }
                } else {
                    reportRecords.put(clientIp, new ReportRecord(1, now));
                }
            }

            String type = request.get("type");
            String authorName = request.get("authorName");
            String content = request.get("content");
            String contact = request.get("contact");

            if (type == null || type.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "举报类型不能为空"
                ));
            }
            if (content == null || content.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "举报内容不能为空"
                ));
            }

            String emailContent = String.format(
                "【网站举报】%s\n\n" +
                "举报类型：%s\n" +
                "举报作者：%s\n" +
                "提交时间：%s\n" +
                "举报人IP：%s\n" +
                "联系方式：%s\n\n" +
                "详细说明：\n%s",
                type,
                type,
                authorName != null ? authorName : "匿名",
                java.time.LocalDateTime.now().toString(),
                clientIp,
                contact != null ? contact : "未提供",
                content
            );

            emailService.sendSimpleMail("tylerxixi2003@163.com", "【网站举报】" + type, emailContent);

            logger.info("举报提交成功 - 类型: {}, 作者: {}, IP: {}", type, authorName, clientIp);

            return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "举报提交成功，管理员将尽快处理！"
            ));

        } catch (Exception e) {
            logger.error("举报提交失败: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of(
                "code", 500,
                "message", "举报提交失败，请稍后重试"
            ));
        }
    }
}