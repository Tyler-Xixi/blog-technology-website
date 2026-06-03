package com.tyler.blog.repository;

import com.tyler.blog.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Integer> {

    /**
     * 根据用户ID获取消息列表
     * @param userId 用户ID
     * @return 消息列表
     */
    List<Message> findByUserId(Long userId);

    /**
     * 根据用户ID获取未读消息列表
     * @param userId 用户ID
     * @return 未读消息列表
     */
    List<Message> findByUserIdAndIsReadFalse(Long userId);

    /**
     * 根据用户ID和资源ID获取消息
     * @param userId 用户ID
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @return 消息实体
     */
    Message findByUserIdAndResourceIdAndResourceType(Long userId, Integer resourceId, String resourceType);
}
