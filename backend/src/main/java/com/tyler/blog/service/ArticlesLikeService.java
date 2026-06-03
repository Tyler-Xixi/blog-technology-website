package com.tyler.blog.service;

import com.tyler.blog.entity.ArticleLike;

import java.util.List;

public interface ArticlesLikeService {

    /**
     * 获取所有点赞
     * @return 点赞列表
     */
    List<ArticleLike> getAllLikes();

    /**
     * 根据ID获取点赞
     * @param id 点赞ID
     * @return 点赞实体
     */
    ArticleLike getLikeById(Integer id);

    /**
     * 根据文章ID获取点赞列表
     * @param articleId 文章ID
     * @return 点赞列表
     */
    List<ArticleLike> getLikesByArticleId(Integer articleId);

    /**
     * 根据用户ID获取点赞列表
     * @param userId 用户ID
     * @return 点赞列表
     */
    List<ArticleLike> getLikesByUserId(Integer userId);

    /**
     * 检查用户是否已点赞文章
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    boolean isLiked(Integer articleId, Integer userId);

    /**
     * 创建点赞
     * @param articleLike 点赞实体
     * @return 创建后的点赞实体
     */
    ArticleLike createLike(ArticleLike articleLike);

    /**
     * 删除点赞
     * @param id 点赞ID
     */
    void deleteLike(Integer id);

    /**
     * 根据文章ID和用户ID删除点赞
     * @param articleId 文章ID
     * @param userId 用户ID
     */
    void deleteLikeByArticleAndUser(Integer articleId, Integer userId);

    /**
     * 统计文章点赞数
     * @param articleId 文章ID
     * @return 点赞数量
     */
    Integer countLikesByArticleId(Integer articleId);

    /**
     * 切换文章点赞状态
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 点赞状态（true为点赞，false为取消点赞）
     */
    boolean toggleLike(Integer articleId, Integer userId);
}
