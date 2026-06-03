package com.tyler.blog.controller;

import com.tyler.blog.entity.ArticleLike;
import com.tyler.blog.service.ArticlesLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/likes")
@CrossOrigin(originPatterns = "*")
public class ArticlesLikeController {

    @Autowired
    private ArticlesLikeService articlesLikeService;

    /**
     * 获取所有点赞
     * @return 点赞列表
     */
    @GetMapping
    public ResponseEntity<List<ArticleLike>> getAllLikes() {
        List<ArticleLike> articleLikes = articlesLikeService.getAllLikes();
        return ResponseEntity.ok(articleLikes);
    }

    /**
     * 根据ID获取点赞
     * @param id 点赞ID
     * @return 点赞实体
     */
    @GetMapping("/{id}")
    public ResponseEntity<ArticleLike> getLikeById(@PathVariable Integer id) {
        ArticleLike articleLike = articlesLikeService.getLikeById(id);
        if (articleLike == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(articleLike);
    }

    /**
     * 根据文章ID获取点赞列表
     * @param articleId 文章ID
     * @return 点赞列表
     */
    @GetMapping("/article/{articleId}")
    public ResponseEntity<List<ArticleLike>> getLikesByArticleId(@PathVariable Integer articleId) {
        List<ArticleLike> articleLikes = articlesLikeService.getLikesByArticleId(articleId);
        return ResponseEntity.ok(articleLikes);
    }

    /**
     * 根据用户ID获取点赞列表
     * @param userId 用户ID
     * @return 点赞列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ArticleLike>> getLikesByUserId(@PathVariable Integer userId) {
        List<ArticleLike> articleLikes = articlesLikeService.getLikesByUserId(userId);
        return ResponseEntity.ok(articleLikes);
    }

    /**
     * 检查用户是否已点赞文章
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    @GetMapping("/check")
    public ResponseEntity<Boolean> checkLike(@RequestParam Integer articleId, @RequestParam Integer userId) {
        boolean isLiked = articlesLikeService.isLiked(articleId, userId);
        return ResponseEntity.ok(isLiked);
    }

    /**
     * 创建点赞
     * @param articleLike 点赞实体
     * @return 创建后的点赞实体
     */
    @PostMapping
    public ResponseEntity<ArticleLike> createLike(@RequestBody ArticleLike articleLike) {
        ArticleLike createdArticleLike = articlesLikeService.createLike(articleLike);
        return ResponseEntity.ok(createdArticleLike);
    }

    /**
     * 删除点赞
     * @param id 点赞ID
     * @return 响应状态
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLike(@PathVariable Integer id) {
        articlesLikeService.deleteLike(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 根据文章ID和用户ID删除点赞
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 响应状态
     */
    @DeleteMapping
    public ResponseEntity<Void> deleteLikeByArticleAndUser(@RequestParam Integer articleId, @RequestParam Integer userId) {
        articlesLikeService.deleteLikeByArticleAndUser(articleId, userId);
        return ResponseEntity.ok().build();
    }

    /**
     * 切换文章点赞状态
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 点赞状态（true为点赞，false为取消点赞）
     */
    @PostMapping("/toggle")
    public ResponseEntity<Boolean> toggleLike(@RequestParam Integer articleId, @RequestParam Integer userId) {
        boolean isLiked = articlesLikeService.toggleLike(articleId, userId);
        return ResponseEntity.ok(isLiked);
    }

    /**
     * 统计文章点赞数
     * @param articleId 文章ID
     * @return 点赞数量
     */
    @GetMapping("/count/{articleId}")
    public ResponseEntity<Integer> countLikesByArticleId(@PathVariable Integer articleId) {
        Integer count = articlesLikeService.countLikesByArticleId(articleId);
        return ResponseEntity.ok(count);
    }
}
