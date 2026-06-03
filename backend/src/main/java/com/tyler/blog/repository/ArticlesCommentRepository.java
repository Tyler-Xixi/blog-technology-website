package com.tyler.blog.repository;

import com.tyler.blog.entity.ArticleComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticlesCommentRepository extends JpaRepository<ArticleComment, Integer> {

    /**
     * 根据文章ID查找评论
     * @param articleId 文章ID
     * @return 评论列表
     */
    List<ArticleComment> findByArticleId(Integer articleId);

    /**
     * 根据文章ID和状态查找评论
     * @param articleId 文章ID
     * @param status 评论状态
     * @return 评论列表
     */
    List<ArticleComment> findByArticleIdAndStatus(Integer articleId, Integer status);

    /**
     * 根据用户ID查找评论
     * @param userId 用户ID
     * @return 评论列表
     */
    List<ArticleComment> findByUserId(Integer userId);

    /**
     * 根据父评论ID查找回复
     * @param parentId 父评论ID
     * @return 回复列表
     */
    List<ArticleComment> findByParentId(Integer parentId);

    /**
     * 根据父评论ID和状态查找回复
     * @param parentId 父评论ID
     * @param status 评论状态
     * @return 回复列表
     */
    List<ArticleComment> findByParentIdAndStatus(Integer parentId, Integer status);

    /**
     * 根据文章ID统计评论数
     * @param articleId 文章ID
     * @return 评论数量
     */
    @Query("SELECT COUNT(*) FROM ArticleComment c WHERE c.articleId = ?1 AND c.status = 1")
    Integer countByArticleId(Integer articleId);

    /**
     * 根据文章ID删除所有评论
     * @param articleId 文章ID
     */
    void deleteByArticleId(Integer articleId);

    /**
     * 根据用户ID删除所有评论
     * @param userId 用户ID
     */
    void deleteByUserId(Integer userId);
}