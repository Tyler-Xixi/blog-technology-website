package com.tyler.blog.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.sql.Timestamp;

@Entity
@Table(name = "file_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileCategory {
    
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
     * 分类标识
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
    @Column(name = "sort_order", columnDefinition = "int default 0")
    private Integer sortOrder;
    
    
}