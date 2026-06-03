package com.tyler.blog.repository;

import com.tyler.blog.entity.ArticlesPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticlesPostRepository extends JpaRepository<ArticlesPost, Integer>, JpaSpecificationExecutor<ArticlesPost> {

    /**
     * 根据标题查找文章
     * @param title 文章标题
     * @return 文章列表
     */
    List<ArticlesPost> findByTitleContaining(String title);

    /**
     * 根据作者ID查找文章
     * @param authorId 作者ID
     * @return 文章列表
     */
    List<ArticlesPost> findByAuthorId(Integer authorId);

    /**
     * 根据分类ID查找文章
     * @param categoryId 分类ID
     * @return 文章列表
     */
    List<ArticlesPost> findByCategoryId(Integer categoryId);

    /**
     * 根据状态查找文章
     * @param status 文章状态
     * @return 文章列表
     */
    List<ArticlesPost> findByStatus(Boolean status);

    /**
     * 根据slug查找文章
     * @param slug URL标识
     * @return 文章实体
     */
    ArticlesPost findBySlug(String slug);

    /**
     * 查找已发布的文章，按发布时间倒序排序
     * @return 文章列表
     */
    @Query("SELECT a FROM ArticlesPost a WHERE a.status = true ORDER BY a.publishedAt DESC")
    List<ArticlesPost> findPublishedArticlesOrderByPublishedAtDesc();

    /**
     * 查找已发布的文章，按浏览量倒序排序
     * @return 文章列表
     */
    @Query("SELECT a FROM ArticlesPost a WHERE a.status = true ORDER BY a.views DESC")
    List<ArticlesPost> findPublishedArticlesOrderByViewsDesc();

    /**
     * 查找已发布的文章，按点赞数倒序排序
     * @return 文章列表
     */
    @Query("SELECT a FROM ArticlesPost a WHERE a.status = true ORDER BY a.likes DESC")
    List<ArticlesPost> findPublishedArticlesOrderByLikesDesc();

    /**
     * 查找已发布的文章，按评论数倒序排序
     * @return 文章列表
     */
    @Query("SELECT a FROM ArticlesPost a WHERE a.status = true ORDER BY a.comments DESC")
    List<ArticlesPost> findPublishedArticlesOrderByCommentsDesc();

    /**
     * 根据标签ID查找文章
     * @param tagId 标签ID
     * @return 文章列表
     */
    @Query("SELECT a FROM ArticlesPost a JOIN ArticleTag at ON a.id = at.articleId WHERE at.tagId = ?1 AND a.status = true ORDER BY a.publishedAt DESC")
    List<ArticlesPost> findArticlesByTagId(Integer tagId);

    /**
     * 统计已发布的文章数量
     * @return 文章数量
     */
    @Query("SELECT COUNT(*) FROM ArticlesPost a WHERE a.status = true")
    Integer countPublishedArticles();

    /**
     * 根据作者ID统计已发布的文章数量
     * @param authorId 作者ID
     * @return 文章数量
     */
    @Query("SELECT COUNT(*) FROM ArticlesPost a WHERE a.authorId = ?1 AND a.status = true")
    Integer countPublishedArticlesByAuthorId(Integer authorId);

    /**
     * 根据分类ID统计已发布的文章数量
     * @param categoryId 分类ID
     * @return 文章数量
     */
    @Query("SELECT COUNT(*) FROM ArticlesPost a WHERE a.categoryId = ?1 AND a.status = true")
    Integer countPublishedArticlesByCategoryId(Integer categoryId);

    /**
     * 根据标签ID统计已发布的文章数量
     * @param tagId 标签ID
     * @return 文章数量
     */
    @Query("SELECT COUNT(DISTINCT a.id) FROM ArticlesPost a JOIN ArticleTag at ON a.id = at.articleId WHERE at.tagId = ?1 AND a.status = true")
    Integer countPublishedArticlesByTagId(Integer tagId);

    List<ArticlesPost> findByIsPublicTrue();

    /**
     * 查找已公开且审核通过的文章
     * @return 文章列表
     */
    @Query("SELECT a FROM ArticlesPost a WHERE a.isPublic = true AND a.isPassed = 1")
    List<ArticlesPost> findByIsPublicTrueAndIsPassedTrue();

    /**
     * 查找特定分类且已公开审核通过的文章
     * @param categoryId 分类ID
     * @return 文章列表
     */
    @Query("SELECT a FROM ArticlesPost a WHERE a.isPublic = true AND a.isPassed = 1 AND a.categoryId = ?1")
    List<ArticlesPost> findByIsPublicTrueAndIsPassedTrueAndCategoryId(Integer categoryId);
}
