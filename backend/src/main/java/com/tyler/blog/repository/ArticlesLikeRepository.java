package com.tyler.blog.repository;

import com.tyler.blog.entity.ArticleLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Administrator
 */
@Repository
public interface ArticlesLikeRepository extends JpaRepository<ArticleLike, Integer> {

    /**
     * 根据文章ID查找点赞
     * @param articleId 文章ID
     * @return 点赞列表
     */
    List<ArticleLike> findByArticleId(Integer articleId);

    /**
     * 根据用户ID查找点赞
     * @param userId 用户ID
     * @return 点赞列表
     */
    List<ArticleLike> findByUserId(Integer userId);

    /**
     * 根据文章ID和用户ID查找点赞
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 点赞实体
     */
    ArticleLike findByArticleIdAndUserId(Integer articleId, Integer userId);

    /**
     * 根据文章ID统计点赞数
     * @param articleId 文章ID
     * @return 点赞数量
     */
    @Query("SELECT COUNT(*) FROM ArticleLike l WHERE l.articleId = ?1")
    Integer countByArticleId(Integer articleId);

    /**
     * 根据文章ID删除所有点赞
     * @param articleId 文章ID
     */
    void deleteByArticleId(Integer articleId);

    /**
     * 根据用户ID删除所有点赞
     * @param userId 用户ID
     */
    void deleteByUserId(Integer userId);

    /**
     * 根据文章ID和用户ID删除点赞
     * @param articleId 文章ID
     * @param userId 用户ID
     */
    void deleteByArticleIdAndUserId(Integer articleId, Integer userId);
}