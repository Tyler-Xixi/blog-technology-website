package com.tyler.blog.repository;

import com.tyler.blog.entity.ArticleLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleLogRepository extends JpaRepository<ArticleLog, Long> {
    List<ArticleLog> findTop20ByOrderByCreatedAtDesc();
    List<ArticleLog> findByArticleIdOrderByCreatedAtDesc(Integer articleId);
    List<ArticleLog> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<ArticleLog> findByResourceTypeOrderByCreatedAtDesc(String resourceType);
}
