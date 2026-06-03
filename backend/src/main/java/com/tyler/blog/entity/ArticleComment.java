package com.tyler.blog.entity;

import jakarta.persistence.*;
import java.sql.Timestamp;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "article_comments")
public class ArticleComment {

    /**
     * 评论ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Integer id;

    /**
     * 文章ID
     */
    @Column(name = "article_id", nullable = false)
    private Integer articleId;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    /**
     * 评论内容
     */
    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    /**
     * 父评论ID（用于回复）
     */
    @Column(name = "parent_id")
    private Integer parentId;

    /**
     * 点赞数
     */
    @Column(name = "likes", columnDefinition = "int unsigned default 0")
    private Integer likes;

    /**
     * 状态：0待审核 1通过 2拒绝
     */
    @Column(name = "status", columnDefinition = "int default 0")
    private Integer status;

    /**
     * 创建时间
     */
    @Column(name = "created_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private Timestamp createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private Timestamp updatedAt;
}