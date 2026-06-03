package com.tyler.blog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleLogMessage {
    
    private Long id;
    private Integer articleId;
    private String articleTitle;
    private Long userId;
    private String username;
    private String actionType;
    private String actionDescription;
    private String resourceType;
    private Integer resourceId;
    private Timestamp createdAt;
}
