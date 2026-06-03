package com.tyler.blog.service.impl;

import com.tyler.blog.entity.Message;
import com.tyler.blog.entity.UserPost;
import com.tyler.blog.repository.MessageRepository;
import com.tyler.blog.repository.UserPostRepository;
import com.tyler.blog.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    private static final Logger logger = LoggerFactory.getLogger(MessageServiceImpl.class);

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserPostRepository userPostRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public Message sendMessage(Long userId, Integer resourceId, String resourceType, String content) {
        try {
            // 构建消息实体
            Message message = Message.builder()
                    .userId(userId)
                    .resourceId(resourceId)
                    .resourceType(resourceType)
                    .content(content)
                    .createdAt(new Timestamp(System.currentTimeMillis()))
                    .isRead(false)
                    .build();

            // 保存到数据库
            Message savedMessage = messageRepository.save(message);
            logger.info("消息发送成功: userId={}, resourceId={}, resourceType={}", userId, resourceId, resourceType);

            // 通过 WebSocket 发送实时消息
            String topic = "/user/" + userId + "/queue/messages";
            messagingTemplate.convertAndSend(topic, savedMessage);
            logger.info("已推送消息到 WebSocket: {}", topic);

            return savedMessage;
        } catch (Exception e) {
            logger.error("发送消息失败", e);
            throw new RuntimeException("发送消息失败", e);
        }
    }

    @Override
    public List<Message> getMessagesByUserId(Long userId) {
        try {
            List<Message> messages = messageRepository.findByUserId(userId);
            logger.info("获取用户消息列表成功: userId={}, 消息数量={}", userId, messages.size());
            return messages;
        } catch (Exception e) {
            logger.error("获取用户消息列表失败", e);
            throw new RuntimeException("获取用户消息列表失败", e);
        }
    }

    @Override
    public List<Message> getUnreadMessagesByUserId(Long userId) {
        try {
            List<Message> messages = messageRepository.findByUserIdAndIsReadFalse(userId);
            logger.info("获取用户未读消息列表成功: userId={}, 未读消息数量={}", userId, messages.size());
            return messages;
        } catch (Exception e) {
            logger.error("获取用户未读消息列表失败", e);
            throw new RuntimeException("获取用户未读消息列表失败", e);
        }
    }

    @Override
    @Transactional
    public Message markAsRead(Integer messageId) {
        try {
            Message message = messageRepository.findById(messageId).orElse(null);
            if (message == null) {
                throw new IllegalArgumentException("消息不存在");
            }
            message.setIsRead(true);
            Message updatedMessage = messageRepository.save(message);
            logger.info("标记消息为已读成功: messageId={}", messageId);
            return updatedMessage;
        } catch (Exception e) {
            logger.error("标记消息为已读失败", e);
            throw new RuntimeException("标记消息为已读失败", e);
        }
    }

    @Override
    @Transactional
    public void deleteMessage(Integer messageId) {
        try {
            messageRepository.deleteById(messageId);
            logger.info("删除消息成功: messageId={}", messageId);
        } catch (Exception e) {
            logger.error("删除消息失败", e);
            throw new RuntimeException("删除消息失败", e);
        }
    }

    @Override
    public Message getMessageByUserIdAndResourceId(Long userId, Integer resourceId, String resourceType) {
        try {
            Message message = messageRepository.findByUserIdAndResourceIdAndResourceType(userId, resourceId, resourceType);
            logger.info("根据用户ID和资源ID获取消息成功: userId={}, resourceId={}, resourceType={}", userId, resourceId, resourceType);
            return message;
        } catch (Exception e) {
            logger.error("根据用户ID和资源ID获取消息失败", e);
            throw new RuntimeException("根据用户ID和资源ID获取消息失败", e);
        }
    }

    @Override
    @Transactional
    public int sendMessageToAllUsers(String content) {
        try {
            // 获取所有用户
            List<UserPost> users = userPostRepository.findAll();
            int count = 0;
            
            for (UserPost user : users) {
                // 构建消息实体
                Message message = Message.builder()
                        .userId(user.getId())
                        .resourceId(0)
                        .resourceType("SYSTEM")
                        .content(content)
                        .createdAt(new Timestamp(System.currentTimeMillis()))
                        .isRead(false)
                        .build();

                // 保存到数据库
                Message savedMessage = messageRepository.save(message);
                count++;
                
                // 通过 WebSocket 发送实时消息
                String topic = "/user/" + user.getId() + "/queue/messages";
                messagingTemplate.convertAndSend(topic, savedMessage);
            }
            
            logger.info("发送消息给所有用户成功: 发送数量={}", count);
            return count;
        } catch (Exception e) {
            logger.error("发送消息给所有用户失败", e);
            throw new RuntimeException("发送消息给所有用户失败", e);
        }
    }
}
