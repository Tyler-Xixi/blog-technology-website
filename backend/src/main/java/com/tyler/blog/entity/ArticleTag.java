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
@Table(name = "article_tags")
public class ArticleTag {

    /**
     * 关联ID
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
     * 标签ID
     */
    @Column(name = "tag_id", nullable = false)
    private Integer tagId;

    /**
     * 创建时间
     */
    @Column(name = "created_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private Timestamp createdAt;
}
