package com.tyler.blog.controller;

import com.tyler.blog.entity.ArticlesPost;
import com.tyler.blog.entity.ArticlesPostDTO;
import com.tyler.blog.service.ArticlesPostService;
import com.tyler.blog.utils.CosUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(originPatterns = "*")
public class ArticlesPostController {

    private static final Logger logger = Logger.getLogger(ArticlesPostController.class.getName());

    @Autowired
    private ArticlesPostService articlesPostService;
    
    @Autowired
    private CosUtils ossUtils;

    /**
     * 获取所有文章（仅返回已公开且审核通过的文章）
     * @return 文章列表
     */
    @GetMapping
    public ResponseEntity<List<ArticlesPost>> getAllArticles() {
        List<ArticlesPost> articles = articlesPostService.getPublicPassedArticles();
        return ResponseEntity.ok(articles);
    }

    /**
     * 获取分类ID为13且已公开审核通过的文章
     * @return 文章列表
     */
    @GetMapping("/category/13")
    public ResponseEntity<List<ArticlesPost>> getArticlesByCategoryId13() {
        List<ArticlesPost> articles = articlesPostService.getPublicPassedArticlesByCategoryId(13);
        return ResponseEntity.ok(articles);
    }

    /**
     * 分页获取文章
     * @param page 页码
     * @param size 每页大小
     * @param sortBy 排序字段
     * @param direction 排序方向
     * @return 分页文章列表
     */
    @GetMapping("/page")
    public ResponseEntity<Page<ArticlesPost>> getArticlesByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ArticlesPost> articles = articlesPostService.getArticlesByPage(pageable);
        return ResponseEntity.ok(articles);
    }

    @GetMapping("/me")
    public ResponseEntity<List<ArticlesPost>> getCurrentUserArticles() {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        List<ArticlesPost> articles = articlesPostService.getArticlesByAuthorId(Math.toIntExact(currentUserId));
        return ResponseEntity.ok(articles);
    }

    /**
     * 根据ID获取文章
     * @param id 文章ID
     * @return 文章实体
     */
    @GetMapping("/{id}")
    public ResponseEntity<ArticlesPost> getArticleById(@PathVariable Integer id) {
        ArticlesPost article = articlesPostService.getArticleById(id);
        if (article == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(article);
    }

    /**
     * 根据slug获取文章
     * @param slug URL标识
     * @return 文章实体
     */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<ArticlesPost> getArticleBySlug(@PathVariable String slug) {
        ArticlesPost article = articlesPostService.getArticleBySlug(slug);
        if (article == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(article);
    }

    /**
     * 创建文章
     * @param articleDTO 文章DTO
     * @return 创建后的文章实体
     */
    @PostMapping
    public ResponseEntity<ArticlesPost> createArticle(@RequestBody ArticlesPostDTO articleDTO) {
        try {
            Long currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ResponseEntity.status(401).build();
            }
            articleDTO.setAuthorId(currentUserId);

            logger.info("开始创建文章: " + (articleDTO.getTitle() != null ? articleDTO.getTitle() : "null"));
            logger.info("内容: " + (articleDTO.getContent() != null ? articleDTO.getContent().substring(0, Math.min(50, articleDTO.getContent().length())) : "null"));
            logger.info("摘要: " + (articleDTO.getExcerpt() != null ? articleDTO.getExcerpt() : "null"));
            logger.info("作者ID: " + articleDTO.getAuthorId());
            logger.info("分类ID: " + articleDTO.getCategoryId());
            logger.info("状态: " + articleDTO.getStatus());
            logger.info("标签数量: " + (articleDTO.getTags() != null ? articleDTO.getTags().size() : 0));
            
            // 转换为实体
            ArticlesPost article = articleDTO.toEntity();
            
            // 处理封面图片上传到OSS
            if (article.getCoverImage() != null && article.getCoverImage().startsWith("data:image/")) {
                try {
                    logger.info("开始上传封面图片到OSS");
                    // 生成临时ID用于图片路径
                    String imageUrl = ossUtils.uploadBase64Image(article.getCoverImage(), "Articles/ArticlesImage/" + article.getAuthorId());
                    article.setCoverImage(imageUrl);
                    logger.info("封面图片上传成功: " + imageUrl);
                } catch (Exception e) {
                    logger.warning("OSS上传失败，清空封面图片: " + e.getMessage());
                    // 清空封面图片，避免保存失败
                    article.setCoverImage(null);
                }
            }
            
            // 保存文章到数据库
            ArticlesPost createdArticle = articlesPostService.createArticle(article, articleDTO.getTags());
            logger.info("文章创建成功: " + createdArticle.getTitle());
            logger.info("创建的文章ID: " + createdArticle.getId());
            logger.info("标签数量: " + createdArticle.getTagCount());
            
            return ResponseEntity.ok(createdArticle);
        } catch (Exception e) {
            logger.severe("文章创建失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * 更新文章
     * @param id 文章ID
     * @param article 文章实体
     * @return 更新后的文章实体
     */
    @PutMapping("/{id}")
    public ResponseEntity<ArticlesPost> updateArticle(@PathVariable Integer id, @RequestBody ArticlesPost article) {
        ArticlesPost updatedArticle = articlesPostService.updateArticle(id, article);
        if (updatedArticle == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedArticle);
    }

    /**
     * 删除文章
     * @param id 文章ID
     * @return 响应状态
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteArticle(@PathVariable Integer id) {
        articlesPostService.deleteArticle(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 批量删除文章
     * @param ids 文章ID列表
     * @return 响应状态
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Void> batchDeleteArticles(@RequestBody List<Integer> ids) {
        articlesPostService.batchDeleteArticles(ids);
        return ResponseEntity.ok().build();
    }

    /**
     * 根据作者ID获取文章列表
     * @param authorId 作者ID
     * @return 文章列表
     */
    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<ArticlesPost>> getArticlesByAuthorId(@PathVariable Integer authorId) {
        List<ArticlesPost> articles = articlesPostService.getArticlesByAuthorId(authorId);
        return ResponseEntity.ok(articles);
    }

    /**
     * 根据分类ID获取文章列表
     * @param categoryId 分类ID
     * @return 文章列表
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ArticlesPost>> getArticlesByCategoryId(@PathVariable Integer categoryId) {
        List<ArticlesPost> articles = articlesPostService.getArticlesByCategoryId(categoryId);
        return ResponseEntity.ok(articles);
    }

    /**
     * 根据标签ID获取文章列表
     * @param tagId 标签ID
     * @return 文章列表
     */
    @GetMapping("/tag/{tagId}")
    public ResponseEntity<List<ArticlesPost>> getArticlesByTagId(@PathVariable Integer tagId) {
        List<ArticlesPost> articles = articlesPostService.getArticlesByTagId(tagId);
        return ResponseEntity.ok(articles);
    }

    /**
     * 获取已发布的文章，按发布时间倒序排序
     * @return 文章列表
     */
    @GetMapping("/published/latest")
    public ResponseEntity<List<ArticlesPost>> getPublishedArticlesOrderByPublishedAtDesc() {
        List<ArticlesPost> articles = articlesPostService.getPublishedArticlesOrderByPublishedAtDesc();
        return ResponseEntity.ok(articles);
    }

    /**
     * 获取已发布的文章，按浏览量倒序排序
     * @return 文章列表
     */
    @GetMapping("/published/popular/views")
    public ResponseEntity<List<ArticlesPost>> getPublishedArticlesOrderByViewsDesc() {
        List<ArticlesPost> articles = articlesPostService.getPublishedArticlesOrderByViewsDesc();
        return ResponseEntity.ok(articles);
    }

    /**
     * 获取已发布的文章，按点赞数倒序排序
     * @return 文章列表
     */
    @GetMapping("/published/popular/likes")
    public ResponseEntity<List<ArticlesPost>> getPublishedArticlesOrderByLikesDesc() {
        List<ArticlesPost> articles = articlesPostService.getPublishedArticlesOrderByLikesDesc();
        return ResponseEntity.ok(articles);
    }

    /**
     * 获取已发布的文章，按评论数倒序排序
     * @return 文章列表
     */
    @GetMapping("/published/popular/comments")
    public ResponseEntity<List<ArticlesPost>> getPublishedArticlesOrderByCommentsDesc() {
        List<ArticlesPost> articles = articlesPostService.getPublishedArticlesOrderByCommentsDesc();
        return ResponseEntity.ok(articles);
    }

    /**
     * 搜索文章
     * @param keyword 搜索关键词
     * @param page 页码
     * @param size 每页大小
     * @return 分页文章列表
     */
    @GetMapping("/search")
    public ResponseEntity<Page<ArticlesPost>> searchArticles(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticlesPost> articles = articlesPostService.searchArticles(keyword, pageable);
        return ResponseEntity.ok(articles);
    }

    /**
     * 增加文章浏览量
     * @param articleId 文章ID
     * @return 更新后的浏览量
     */
    @PostMapping("/{articleId}/views/increment")
    public ResponseEntity<Integer> incrementArticleViews(@PathVariable Integer articleId) {
        Integer views = articlesPostService.incrementArticleViews(articleId);
        return ResponseEntity.ok(views);
    }

    /**
     * 增加文章点赞数
     * @param articleId 文章ID
     * @param request 请求体，包含userId
     * @return 更新后的点赞数
     */
    @PostMapping("/{articleId}/likes/increment")
    public ResponseEntity<Integer> incrementArticleLikes(@PathVariable Integer articleId, @RequestBody(required = false) Map<String, Object> request) {
        Integer userId = getCurrentUserIdAsInteger();
        if (userId == null) {
            userId = extractUserIdFromRequest(request);
        }
        if (userId == null) {
            return ResponseEntity.status(401).body(0);
        }
        Integer likes = articlesPostService.incrementArticleLikes(articleId, userId);
        return ResponseEntity.ok(likes);
    }

    /**
     * 减少文章点赞数
     * @param articleId 文章ID
     * @param request 请求体，包含userId
     * @return 更新后的点赞数
     */
    @PostMapping("/{articleId}/likes/decrement")
    public ResponseEntity<Integer> decrementArticleLikes(@PathVariable Integer articleId, @RequestBody(required = false) Map<String, Object> request) {
        Integer userId = getCurrentUserIdAsInteger();
        if (userId == null) {
            userId = extractUserIdFromRequest(request);
        }
        if (userId == null) {
            return ResponseEntity.status(401).body(0);
        }
        Integer likes = articlesPostService.decrementArticleLikes(articleId, userId);
        return ResponseEntity.ok(likes);
    }
    
    /**
     * 检查用户是否已经给文章点过赞
     * @param articleId 文章ID
     * @param request 请求体，包含userId
     * @return 如果已点赞返回true，否则返回false
     */
    @PostMapping("/{articleId}/likes/check")
    public ResponseEntity<Boolean> checkUserLikeStatus(@PathVariable Integer articleId, @RequestBody(required = false) Map<String, Object> request) {
        Integer userId = getCurrentUserIdAsInteger();
        if (userId == null) {
            userId = extractUserIdFromRequest(request);
        }
        if (userId == null) {
            return ResponseEntity.status(401).body(false);
        }
        boolean hasLiked = articlesPostService.hasUserLikedArticle(articleId, userId);
        return ResponseEntity.ok(hasLiked);
    }

    /**
     * 发布文章
     * @param id 文章ID
     * @return 发布后的文章实体
     */
    @PostMapping("/{id}/publish")
    public ResponseEntity<ArticlesPost> publishArticle(@PathVariable Integer id) {
        ArticlesPost article = articlesPostService.publishArticle(id);
        if (article == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(article);
    }

    /**
     * 保存草稿
     * @param article 文章实体
     * @return 保存后的文章实体
     */
    @PostMapping("/draft")
    public ResponseEntity<ArticlesPost> saveDraftArticle(@RequestBody ArticlesPost article) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        article.setAuthorId(currentUserId);
        ArticlesPost savedArticle = articlesPostService.saveDraftArticle(article);
        return ResponseEntity.ok(savedArticle);
    }

    /**
     * 增加文章评论数
     * @param articleId 文章ID
     * @return 更新后的评论数
     */
    @PostMapping("/{articleId}/comments/increment")
    public ResponseEntity<Integer> incrementArticleComments(@PathVariable Integer articleId) {
        Integer comments = articlesPostService.incrementArticleComments(articleId);
        return ResponseEntity.ok(comments);
    }

    /**
     * 减少文章评论数
     * @param articleId 文章ID
     * @return 更新后的评论数
     */
    @PostMapping("/{articleId}/comments/decrement")
    public ResponseEntity<Integer> decrementArticleComments(@PathVariable Integer articleId) {
        Integer comments = articlesPostService.decrementArticleComments(articleId);
        return ResponseEntity.ok(comments);
    }

    /**
     * 统计已发布的文章数量
     * @return 文章数量
     */
    @GetMapping("/count/published")
    public ResponseEntity<Integer> countPublishedArticles() {
        Integer count = articlesPostService.countPublishedArticles();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/me/count")
    public ResponseEntity<Integer> countCurrentUserPublishedArticles() {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        Integer count = articlesPostService.countPublishedArticlesByAuthorId(Math.toIntExact(currentUserId));
        return ResponseEntity.ok(count);
    }

    /**
     * 根据作者ID统计已发布的文章数量
     * @param authorId 作者ID
     * @return 文章数量
     */
    @GetMapping("/count/author/{authorId}")
    public ResponseEntity<Integer> countPublishedArticlesByAuthorId(@PathVariable Integer authorId) {
        Integer count = articlesPostService.countPublishedArticlesByAuthorId(authorId);
        return ResponseEntity.ok(count);
    }

    /**
     * 根据分类ID统计已发布的文章数量
     * @param categoryId 分类ID
     * @return 文章数量
     */
    @GetMapping("/count/category/{categoryId}")
    public ResponseEntity<Integer> countPublishedArticlesByCategoryId(@PathVariable Integer categoryId) {
        Integer count = articlesPostService.countPublishedArticlesByCategoryId(categoryId);
        return ResponseEntity.ok(count);
    }

    /**
     * 根据标签ID统计已发布的文章数量
     * @param tagId 标签ID
     * @return 文章数量
     */
    @GetMapping("/count/tag/{tagId}")
    public ResponseEntity<Integer> countPublishedArticlesByTagId(@PathVariable Integer tagId) {
        Integer count = articlesPostService.countPublishedArticlesByTagId(tagId);
        return ResponseEntity.ok(count);
    }

    @PutMapping("/{id}/public")
    public ResponseEntity<ArticlesPost> setArticlePublic(@PathVariable Integer id) {
        try {
            ArticlesPost article = articlesPostService.setArticlePublic(id);
            return ResponseEntity.ok(article);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 设置文章审核通过
     * @param id 文章ID
     * @return 更新后的文章实体
     */
    @PutMapping("/{id}/passed")
    public ResponseEntity<ArticlesPost> setArticlePassed(@PathVariable Integer id) {
        try {
            ArticlesPost article = articlesPostService.setArticlePassed(id);
            return ResponseEntity.ok(article);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 拒绝文章
     * @param id 文章ID
     * @param request 请求体，包含拒绝原因
     * @return 更新后的文章实体
     */
    @PutMapping("/{id}/reject")
    public ResponseEntity<ArticlesPost> rejectArticle(@PathVariable Integer id, @RequestBody java.util.Map<String, Object> request) {
        try {
            String reason = (String) request.get("reason");
            if (reason == null || reason.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            ArticlesPost article = articlesPostService.rejectArticle(id, reason);
            return ResponseEntity.ok(article);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal == null || "anonymousUser".equals(principal)) {
            return null;
        }
        if (principal instanceof Long) {
            return (Long) principal;
        }
        if (principal instanceof Number) {
            return ((Number) principal).longValue();
        }

        try {
            return Long.parseLong(principal.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer getCurrentUserIdAsInteger() {
        Long userId = getCurrentUserId();
        return userId == null ? null : Math.toIntExact(userId);
    }

    private Integer extractUserIdFromRequest(Map<String, Object> request) {
        if (request == null) {
            return null;
        }
        Object userIdObj = request.get("userId");
        if (userIdObj == null) {
            return null;
        }
        if (userIdObj instanceof Number) {
            return ((Number) userIdObj).intValue();
        }
        try {
            return Integer.parseInt(userIdObj.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
