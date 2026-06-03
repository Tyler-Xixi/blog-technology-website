package com.tyler.blog.controller;

import com.tyler.blog.dto.ArticleLogMessage;
import com.tyler.blog.entity.ArticleLog;
import com.tyler.blog.service.ArticleLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/article-logs")
@CrossOrigin(originPatterns = "*")
public class ArticleLogController {

    @Autowired
    private ArticleLogService articleLogService;

    @GetMapping("/recent")
    public ResponseEntity<Map<String, Object>> getRecentLogs() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<ArticleLog> logs = articleLogService.getRecentLogs();
            response.put("success", true);
            response.put("data", logs);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/article/{articleId}")
    public ResponseEntity<Map<String, Object>> getLogsByArticleId(@PathVariable Integer articleId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<ArticleLog> logs = articleLogService.getLogsByArticleId(articleId);
            response.put("success", true);
            response.put("data", logs);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getLogsByUserId(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<ArticleLog> logs = articleLogService.getLogsByUserId(userId);
            response.put("success", true);
            response.put("data", logs);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
