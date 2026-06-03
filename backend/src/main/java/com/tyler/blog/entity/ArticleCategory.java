package com.tyler.blog.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@Table(name = "article_categories")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ArticleCategory {

    /**
     * 分类ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Integer id;

    /**
     * 分类名称
     */
    @Column(name = "name", nullable = false, length = 50, unique = true)
    private String name;

    /**
     * URL标识
     */
    @Column(name = "slug", nullable = false, length = 50, unique = true)
    private String slug;

    /**
     * 分类描述
     */
    @Column(name = "description", length = 200)
    private String description;

    /**
     * 排序顺序
     */
    @Column(name = "sort_order", columnDefinition = "int unsigned default 0")
    private Integer sortOrder;
}
