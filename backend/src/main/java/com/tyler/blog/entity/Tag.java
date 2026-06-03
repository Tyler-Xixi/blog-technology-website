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
@Table(name = "tags")
public class Tag {

    /**
     * 标签ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Integer id;

    /**
     * 标签名称
     */
    @Column(name = "name", nullable = false, length = 50, unique = true)
    private String name;

    /**
     * URL标识
     */
    @Column(name = "slug", nullable = false, length = 50, unique = true)
    private String slug;

    /**
     * 标签描述
     */
    @Column(name = "description", length = 200)
    private String description;

    /**
     * 使用次数
     */
    @Column(name = "count", columnDefinition = "int unsigned default 0")
    private Integer count;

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
