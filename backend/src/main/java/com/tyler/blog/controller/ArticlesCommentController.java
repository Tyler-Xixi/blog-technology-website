package com.tyler.blog.controller;

import com.tyler.blog.entity.ArticleComment;
import com.tyler.blog.service.ArticlesCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(originPatterns = "*")
public class ArticlesCommentController {

    @Autowired
    private ArticlesCommentService articlesCommentService;

    /**
     * 获取所有评论
     * @return 评论列表
     */
    @GetMapping
    public ResponseEntity<List<ArticleComment>> getAllComments() {
        List<ArticleComment> articleComments = articlesCommentService.getAllComments();
        return ResponseEntity.ok(articleComments);
    }

    /**
     * 根据ID获取评论
     * @param id 评论ID
     * @return 评论实体
     */
    @GetMapping("/{id}")
    public ResponseEntity<ArticleComment> getCommentById(@PathVariable Integer id) {
        ArticleComment articleComment = articlesCommentService.getCommentById(id);
        if (articleComment == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(articleComment);
    }

    /**
     * 根据文章ID获取评论列表
     * @param articleId 文章ID
     * @return 评论列表
     */
    @GetMapping("/article/{articleId}")
    public ResponseEntity<List<ArticleComment>> getCommentsByArticleId(@PathVariable Integer articleId) {
        List<ArticleComment> articleComments = articlesCommentService.getCommentsByArticleId(articleId);
        return ResponseEntity.ok(articleComments);
    }

    /**
     * 根据父评论ID获取回复列表
     * @param parentId 父评论ID
     * @return 回复列表
     */
    @GetMapping("/replies/{parentId}")
    public ResponseEntity<List<ArticleComment>> getRepliesByParentId(@PathVariable Integer parentId) {
        List<ArticleComment> replies = articlesCommentService.getRepliesByParentId(parentId);
        return ResponseEntity.ok(replies);
    }

    /**
     * 创建评论
     * @param articleComment 评论实体
     * @return 创建后的评论实体
     */
    @PostMapping
    public ResponseEntity<ArticleComment> createComment(@RequestBody ArticleComment articleComment) {
        Integer currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        articleComment.setUserId(currentUserId);
        ArticleComment createdArticleComment = articlesCommentService.createComment(articleComment);
        return ResponseEntity.ok(createdArticleComment);
    }

    /**
     * 更新评论
     * @param id 评论ID
     * @param articleComment 评论实体
     * @return 更新后的评论实体
     */
    @PutMapping("/{id}")
    public ResponseEntity<ArticleComment> updateComment(@PathVariable Integer id, @RequestBody ArticleComment articleComment) {
        Integer currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        ArticleComment existingComment = articlesCommentService.getCommentById(id);
        if (existingComment == null) {
            return ResponseEntity.notFound().build();
        }
        if (!currentUserId.equals(existingComment.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        articleComment.setId(id);
        articleComment.setUserId(currentUserId);
        ArticleComment updatedArticleComment = articlesCommentService.updateComment(articleComment);
        return ResponseEntity.ok(updatedArticleComment);
    }

    /**
     * 删除评论
     * @param id 评论ID
     * @return 响应状态
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Integer id) {
        Integer currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        ArticleComment existingComment = articlesCommentService.getCommentById(id);
        if (existingComment == null) {
            return ResponseEntity.notFound().build();
        }
        if (!currentUserId.equals(existingComment.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        articlesCommentService.deleteComment(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 增加评论点赞数
     * @param id 评论ID
     * @return 响应状态
     */
    @PostMapping("/{id}/like")
    public ResponseEntity<Void> likeComment(@PathVariable Integer id) {
        articlesCommentService.incrementCommentLikes(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 减少评论点赞数
     * @param id 评论ID
     * @return 响应状态
     */
    @PostMapping("/{id}/unlike")
    public ResponseEntity<Void> unlikeComment(@PathVariable Integer id) {
        articlesCommentService.decrementCommentLikes(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 审核评论
     * @param id 评论ID
     * @param status 审核状态
     * @return 响应状态
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<Void> approveComment(@PathVariable Integer id, @RequestParam Integer status) {
        articlesCommentService.approveComment(id, status);
        return ResponseEntity.ok().build();
    }
    
    /**
     * 根据评论ID获取用户ID
     * @param id 评论ID
     * @return 用户ID
     */
    @GetMapping("/{id}/userId")
    public ResponseEntity<Integer> getUserIdByCommentId(@PathVariable Integer id) {
        ArticleComment articleComment = articlesCommentService.getCommentById(id);
        if (articleComment == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(articleComment.getUserId());
    }

    private Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof Number) {
            return ((Number) principal).intValue();
        }
        if (principal instanceof String) {
            String principalValue = (String) principal;
            if ("anonymousUser".equals(principalValue)) {
                return null;
            }
            try {
                return Integer.parseInt(principalValue);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }
}
