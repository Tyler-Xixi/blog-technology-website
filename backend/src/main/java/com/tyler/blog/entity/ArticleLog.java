package com.tyler.blog.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.sql.Timestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "article_logs")
public class ArticleLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "article_id")
    private Integer articleId;
    
    @Column(name = "article_title")
    private String articleTitle;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "username")
    private String username;
    
    @Column(name = "action_type")
    private String actionType;
    
    @Column(name = "action_description")
    private String actionDescription;
    
    @Column(name = "operation_type")
    private String operationType;
    
    @Column(name = "resource_type")
    private String resourceType;
    
    @Column(name = "resource_id")
    private Integer resourceId;
    
    @Column(name = "created_at")
    private Timestamp createdAt;
}
