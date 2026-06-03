package com.tyler.blog.controller;

import com.tyler.blog.entity.Message;
import com.tyler.blog.repository.MessageRepository;
import com.tyler.blog.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(originPatterns = "*")
public class MessageController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    private MessageService messageService;

    @Autowired
    private MessageRepository messageRepository;

    /**
     * 获取用户消息列表
     * @param userId 用户ID
     * @return 消息列表
     */
    @GetMapping
    public ResponseEntity<List<Message>> getMessages(@RequestParam(required = false) Long userId) {
        try {
            Long currentUserId = resolveCurrentMessageUserId(userId);
            if (currentUserId == null) {
                return ResponseEntity.status(401).body(null);
            }
            if (userId != null && !userId.equals(currentUserId)) {
                return ResponseEntity.status(403).body(null);
            }

            List<Message> messages = messageService.getMessagesByUserId(currentUserId);
            logger.info("获取用户消息列表成功: userId={}, 消息数量={}", currentUserId, messages.size());
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            logger.error("获取用户消息列表失败", e);
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * 获取用户未读消息列表
     * @param userId 用户ID
     * @return 未读消息列表
     */
    @GetMapping("/unread")
    public ResponseEntity<List<Message>> getUnreadMessages(@RequestParam(required = false) Long userId) {
        try {
            Long currentUserId = resolveCurrentMessageUserId(userId);
            if (currentUserId == null) {
                return ResponseEntity.status(401).body(null);
            }
            if (userId != null && !userId.equals(currentUserId)) {
                return ResponseEntity.status(403).body(null);
            }

            List<Message> messages = messageService.getUnreadMessagesByUserId(currentUserId);
            logger.info("获取用户未读消息列表成功: userId={}, 未读消息数量={}", currentUserId, messages.size());
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            logger.error("获取用户未读消息列表失败", e);
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * 标记消息为已读
     * @param messageId 消息ID
     * @return 更新后的消息实体
     */
    @PutMapping("/{messageId}/read")
    public ResponseEntity<Message> markAsRead(@PathVariable Integer messageId) {
        try {
            Long currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ResponseEntity.status(401).body(null);
            }
            Message existingMessage = messageRepository.findById(messageId).orElse(null);
            if (existingMessage == null) {
                return ResponseEntity.notFound().build();
            }
            if (!currentUserId.equals(existingMessage.getUserId())) {
                return ResponseEntity.status(403).body(null);
            }

            Message message = messageService.markAsRead(messageId);
            logger.info("标记消息为已读成功: messageId={}", messageId);
            return ResponseEntity.ok(message);
        } catch (Exception e) {
            logger.error("标记消息为已读失败", e);
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * 删除消息
     * @param messageId 消息ID
     * @return 响应状态
     */
    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Integer messageId) {
        try {
            Long currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ResponseEntity.status(401).build();
            }
            Message existingMessage = messageRepository.findById(messageId).orElse(null);
            if (existingMessage == null) {
                return ResponseEntity.notFound().build();
            }
            if (!currentUserId.equals(existingMessage.getUserId())) {
                return ResponseEntity.status(403).build();
            }

            messageService.deleteMessage(messageId);
            logger.info("删除消息成功: messageId={}", messageId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("删除消息失败", e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 发送消息给所有用户
     * @param content 消息内容
     * @return 发送的消息数量
     */
    @PostMapping("/broadcast")
    public ResponseEntity<Integer> sendMessageToAllUsers(@RequestParam String content) {
        try {
            int count = messageService.sendMessageToAllUsers(content);
            logger.info("发送消息给所有用户成功: 发送数量={}", count);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            logger.error("发送消息给所有用户失败", e);
            return ResponseEntity.status(500).body(null);
        }
    }

    private Long resolveCurrentMessageUserId(Long fallbackUserId) {
        Long currentUserId = getCurrentUserId();
        return currentUserId != null ? currentUserId : fallbackUserId;
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal == null || "anonymousUser".equals(principal)) {
            return null;
        }
        if (principal instanceof Long) {
            return (Long) principal;
        }
        if (principal instanceof Number) {
            return ((Number) principal).longValue();
        }

        try {
            return Long.parseLong(principal.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
