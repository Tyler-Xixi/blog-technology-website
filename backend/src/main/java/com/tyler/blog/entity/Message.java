package com.tyler.blog.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.sql.Timestamp;

@Entity
@Table(name = "message")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {

    /**
     * 消息ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Integer id;

    /**
     * 相关用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 资源ID（文章或文件ID）
     */
    @Column(name = "resource_id", nullable = true)
    private Integer resourceId;

    /**
     * 资源类型：ARTICLE 或 FILE
     */
    @Column(name = "resource_type", nullable = false, length = 20)
    private String resourceType;

    /**
     * 消息内容
     */
    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    /**
     * 创建时间
     */
    @Column(name = "created_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private Timestamp createdAt;

    /**
     * 是否已读
     */
    @Column(name = "is_read", columnDefinition = "tinyint default 0")
    private Boolean isRead;
}
