package com.tyler.blog.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tyler.blog.config.RedisPubSubConfig;
import com.tyler.blog.dto.ArticleLogMessage;
import com.tyler.blog.entity.ArticleLog;
import com.tyler.blog.entity.UserPost;
import com.tyler.blog.repository.ArticleLogRepository;
import com.tyler.blog.repository.UserPostRepository;
import com.tyler.blog.service.ArticleLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.List;

@Service
public class ArticleLogServiceImpl implements ArticleLogService {

    private static final Logger logger = LoggerFactory.getLogger(ArticleLogServiceImpl.class);

    @Autowired
    private ArticleLogRepository articleLogRepository;

    @Autowired
    private UserPostRepository userPostRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void logArticleAction(Integer articleId, String articleTitle, Long userId, String username, String actionType, String actionDescription) {
        if (username == null && userId != null) {
            username = getUserNameById(userId);
        }
        
        ArticleLogMessage logMessage = ArticleLogMessage.builder()
                .articleId(articleId)
                .articleTitle(articleTitle)
                .userId(userId)
                .username(username)
                .actionType(actionType)
                .actionDescription(actionDescription)
                .resourceType("ARTICLE")
                .resourceId(articleId)
                .createdAt(new Timestamp(System.currentTimeMillis()))
                .build();

        sendMessage(logMessage);
    }

    @Override
    public void logFileAction(Integer fileId, String fileName, Long userId, String username, String actionType, String actionDescription) {
        if (username == null && userId != null) {
            username = getUserNameById(userId);
        }
        
        ArticleLogMessage logMessage = ArticleLogMessage.builder()
                .articleId(null)
                .articleTitle(fileName)
                .userId(userId)
                .username(username)
                .actionType(actionType)
                .actionDescription(actionDescription)
                .resourceType("FILE")
                .resourceId(fileId)
                .createdAt(new Timestamp(System.currentTimeMillis()))
                .build();

        sendMessage(logMessage);
    }

    private String getUserNameById(Long userId) {
        if (userId == null) return null;
        try {
            UserPost user = userPostRepository.findById(userId).orElse(null);
            return user != null ? user.getUserName() : null;
        } catch (Exception e) {
            logger.warn("获取用户名失败: userId={}", userId);
            return null;
        }
    }

    private void sendMessage(ArticleLogMessage logMessage) {
        try {
            String messageJson = objectMapper.writeValueAsString(logMessage);
            redisTemplate.convertAndSend(RedisPubSubConfig.ARTICLE_LOG_CHANNEL, messageJson);
            logger.info("已发送日志消息到Redis: {}", messageJson);
        } catch (Exception e) {
            logger.error("发送日志消息失败", e);
        }
    }

    @Override
    public void handleMessage(byte[] message) {
        try {
            String messageJson = new String(message, StandardCharsets.UTF_8);
            logger.info("收到Redis消息: {}", messageJson);

            if (messageJson.startsWith("\"") && messageJson.endsWith("\"")) {
                messageJson = messageJson.substring(1, messageJson.length() - 1);
                messageJson = messageJson.replace("\\\"", "\"");
            }

            ArticleLogMessage logMessage = objectMapper.readValue(messageJson, ArticleLogMessage.class);

            saveToDatabase(logMessage);

            pushToWebSocket(logMessage);
        } catch (Exception e) {
            logger.error("处理Redis消息失败", e);
        }
    }

    private void saveToDatabase(ArticleLogMessage logMessage) {
        try {
            ArticleLog articleLog = ArticleLog.builder()
                    .articleId(logMessage.getArticleId())
                    .articleTitle(logMessage.getArticleTitle())
                    .userId(logMessage.getUserId())
                    .username(logMessage.getUsername())
                    .actionType(logMessage.getActionType())
                    .actionDescription(logMessage.getActionDescription())
                    .operationType(logMessage.getActionType())
                    .resourceType(logMessage.getResourceType())
                    .resourceId(logMessage.getResourceId())
                    .createdAt(logMessage.getCreatedAt())
                    .build();

            articleLogRepository.save(articleLog);
            logger.info("日志已保存到数据库: resourceType={}, resourceId={}, action={}, username={}", 
                logMessage.getResourceType(), logMessage.getResourceId(), logMessage.getActionType(), logMessage.getUsername());
        } catch (Exception e) {
            logger.error("保存日志到数据库失败", e);
        }
    }

    private void pushToWebSocket(ArticleLogMessage logMessage) {
        try {
            messagingTemplate.convertAndSend("/topic/article-logs", logMessage);
            logger.info("已推送消息到WebSocket: /topic/article-logs");
        } catch (Exception e) {
            logger.error("推送消息到WebSocket失败", e);
        }
    }

    @Override
    public List<ArticleLog> getRecentLogs() {
        return articleLogRepository.findTop20ByOrderByCreatedAtDesc();
    }

    @Override
    public List<ArticleLog> getLogsByArticleId(Integer articleId) {
        return articleLogRepository.findByArticleIdOrderByCreatedAtDesc(articleId);
    }

    @Override
    public List<ArticleLog> getLogsByUserId(Long userId) {
        return articleLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<ArticleLog> getLogsByResourceType(String resourceType) {
        return articleLogRepository.findByResourceTypeOrderByCreatedAtDesc(resourceType);
    }
}
