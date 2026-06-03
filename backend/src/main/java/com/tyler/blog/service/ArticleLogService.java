package com.tyler.blog.service;

import com.tyler.blog.entity.ArticleLog;

import java.util.List;

public interface ArticleLogService {
    
    void logArticleAction(Integer articleId, String articleTitle, Long userId, String username, String actionType, String actionDescription);
    
    void logFileAction(Integer fileId, String fileName, Long userId, String username, String actionType, String actionDescription);
    
    void handleMessage(byte[] message);
    
    List<ArticleLog> getRecentLogs();
    
    List<ArticleLog> getLogsByArticleId(Integer articleId);
    
    List<ArticleLog> getLogsByUserId(Long userId);
    
    List<ArticleLog> getLogsByResourceType(String resourceType);
}
