package com.tyler.blog.service;

import com.tyler.blog.entity.Message;
import java.util.List;

public interface MessageService {

    /**
     * 发送消息
     * @param userId 用户ID
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @param content 消息内容
     * @return 消息实体
     */
    Message sendMessage(Long userId, Integer resourceId, String resourceType, String content);

    /**
     * 根据用户ID获取消息列表
     * @param userId 用户ID
     * @return 消息列表
     */
    List<Message> getMessagesByUserId(Long userId);

    /**
     * 根据用户ID获取未读消息列表
     * @param userId 用户ID
     * @return 未读消息列表
     */
    List<Message> getUnreadMessagesByUserId(Long userId);

    /**
     * 标记消息为已读
     * @param messageId 消息ID
     * @return 更新后的消息实体
     */
    Message markAsRead(Integer messageId);

    /**
     * 删除消息
     * @param messageId 消息ID
     */
    void deleteMessage(Integer messageId);

    /**
     * 根据用户ID和资源ID获取消息
     * @param userId 用户ID
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @return 消息实体
     */
    Message getMessageByUserIdAndResourceId(Long userId, Integer resourceId, String resourceType);

    /**
     * 发送消息给所有用户
     * @param content 消息内容
     * @return 发送的消息数量
     */
    int sendMessageToAllUsers(String content);
}
