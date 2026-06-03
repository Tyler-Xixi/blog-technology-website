package com.tyler.blog.service;

import com.tyler.blog.entity.ArticleComment;
import java.util.List;

public interface ArticlesCommentService {

    /**
     * 获取所有评论
     * @return 评论列表
     */
    List<ArticleComment> getAllComments();

    /**
     * 根据ID获取评论
     * @param id 评论ID
     * @return 评论实体
     */
    ArticleComment getCommentById(Integer id);

    /**
     * 根据文章ID获取评论列表
     * @param articleId 文章ID
     * @return 评论列表
     */
    List<ArticleComment> getCommentsByArticleId(Integer articleId);

    /**
     * 根据用户ID获取评论列表
     * @param userId 用户ID
     * @return 评论列表
     */
    List<ArticleComment> getCommentsByUserId(Integer userId);

    /**
     * 根据父评论ID获取回复列表
     * @param parentId 父评论ID
     * @return 回复列表
     */
    List<ArticleComment> getRepliesByParentId(Integer parentId);

    /**
     * 创建评论
     * @param articleComment 评论实体
     * @return 创建后的评论实体
     */
    ArticleComment createComment(ArticleComment articleComment);

    /**
     * 更新评论
     * @param articleComment 评论实体
     * @return 更新后的评论实体
     */
    ArticleComment updateComment(ArticleComment articleComment);

    /**
     * 删除评论
     * @param id 评论ID
     */
    void deleteComment(Integer id);

    /**
     * 统计文章评论数
     * @param articleId 文章ID
     * @return 评论数量
     */
    Integer countCommentsByArticleId(Integer articleId);

    /**
     * 增加评论点赞数
     * @param commentId 评论ID
     */
    void incrementCommentLikes(Integer commentId);

    /**
     * 减少评论点赞数
     * @param commentId 评论ID
     */
    void decrementCommentLikes(Integer commentId);

    /**
     * 审核评论
     * @param commentId 评论ID
     * @param status 审核状态
     */
    void approveComment(Integer commentId, Integer status);
}
