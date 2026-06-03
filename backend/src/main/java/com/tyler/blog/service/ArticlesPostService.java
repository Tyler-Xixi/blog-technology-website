package com.tyler.blog.service;

import com.tyler.blog.entity.ArticlesPost;
import com.tyler.blog.entity.ArticlesPostDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ArticlesPostService {

    /**
     * 获取所有文章
     * @return 文章列表
     */
    List<ArticlesPost> getAllArticles();

    /**
     * 获取所有公开文章
     * @return 公开文章列表
     */
    List<ArticlesPost> getPublicArticles();

    /**
     * 获取所有公开且审核通过的文章
     * @return 公开且审核通过的文章列表
     */
    List<ArticlesPost> getPublicPassedArticles();

    /**
     * 获取特定分类且已公开审核通过的文章
     * @param categoryId 分类ID
     * @return 特定分类且已公开审核通过的文章列表
     */
    List<ArticlesPost> getPublicPassedArticlesByCategoryId(Integer categoryId);

    /**
     * 分页获取文章
     * @param pageable 分页参数
     * @return 分页文章列表
     */
    Page<ArticlesPost> getArticlesByPage(Pageable pageable);

    /**
     * 根据ID获取文章
     * @param id 文章ID
     * @return 文章实体
     */
    ArticlesPost getArticleById(Integer id);

    /**
     * 根据slug获取文章
     * @param slug URL标识
     * @return 文章实体
     */
    ArticlesPost getArticleBySlug(String slug);

    /**
     * 创建文章
     * @param article 文章实体
     * @return 创建后的文章实体
     */
    ArticlesPost createArticle(ArticlesPost article);

    /**
     * 创建文章（带标签）
     * @param article 文章实体
     * @param tags 标签列表
     * @return 创建后的文章实体
     */
    ArticlesPost createArticle(ArticlesPost article, List<ArticlesPostDTO.TagDTO> tags);

    /**
     * 更新文章
     * @param id 文章ID
     * @param article 文章实体
     * @return 更新后的文章实体
     */
    ArticlesPost updateArticle(Integer id, ArticlesPost article);

    /**
     * 删除文章
     * @param id 文章ID
     */
    void deleteArticle(Integer id);

    /**
     * 根据作者ID获取文章列表
     * @param authorId 作者ID
     * @return 文章列表
     */
    List<ArticlesPost> getArticlesByAuthorId(Integer authorId);

    /**
     * 根据分类ID获取文章列表
     * @param categoryId 分类ID
     * @return 文章列表
     */
    List<ArticlesPost> getArticlesByCategoryId(Integer categoryId);

    /**
     * 根据状态获取文章列表
     * @param status 文章状态
     * @return 文章列表
     */
    List<ArticlesPost> getArticlesByStatus(Boolean status);

    /**
     * 查找已发布的文章，按发布时间倒序排序
     * @return 文章列表
     */
    List<ArticlesPost> getPublishedArticlesOrderByPublishedAtDesc();

    /**
     * 查找已发布的文章，按浏览量倒序排序
     * @return 文章列表
     */
    List<ArticlesPost> getPublishedArticlesOrderByViewsDesc();

    /**
     * 查找已发布的文章，按点赞数倒序排序
     * @return 文章列表
     */
    List<ArticlesPost> getPublishedArticlesOrderByLikesDesc();

    /**
     * 查找已发布的文章，按评论数倒序排序
     * @return 文章列表
     */
    List<ArticlesPost> getPublishedArticlesOrderByCommentsDesc();

    /**
     * 根据标签ID获取文章列表
     * @param tagId 标签ID
     * @return 文章列表
     */
    List<ArticlesPost> getArticlesByTagId(Integer tagId);

    /**
     * 统计已发布的文章数量
     * @return 文章数量
     */
    Integer countPublishedArticles();

    /**
     * 根据作者ID统计已发布的文章数量
     * @param authorId 作者ID
     * @return 文章数量
     */
    Integer countPublishedArticlesByAuthorId(Integer authorId);

    /**
     * 根据分类ID统计已发布的文章数量
     * @param categoryId 分类ID
     * @return 文章数量
     */
    Integer countPublishedArticlesByCategoryId(Integer categoryId);

    /**
     * 根据标签ID统计已发布的文章数量
     * @param tagId 标签ID
     * @return 文章数量
     */
    Integer countPublishedArticlesByTagId(Integer tagId);

    /**
     * 增加文章浏览量
     * @param articleId 文章ID
     * @return 更新后的浏览量
     */
    Integer incrementArticleViews(Integer articleId);

    /**
     * 增加文章点赞数
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 更新后的点赞数
     */
    Integer incrementArticleLikes(Integer articleId, Integer userId);

    /**
     * 减少文章点赞数
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 更新后的点赞数
     */
    Integer decrementArticleLikes(Integer articleId, Integer userId);
    
    /**
     * 检查用户是否已经给文章点过赞
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 如果已点赞返回true，否则返回false
     */
    boolean hasUserLikedArticle(Integer articleId, Integer userId);

    /**
     * 增加文章评论数
     * @param articleId 文章ID
     * @return 更新后的评论数
     */
    Integer incrementArticleComments(Integer articleId);

    /**
     * 减少文章评论数
     * @param articleId 文章ID
     * @return 更新后的评论数
     */
    Integer decrementArticleComments(Integer articleId);

    /**
     * 发布文章
     * @param id 文章ID
     * @return 发布后的文章实体
     */
    ArticlesPost publishArticle(Integer id);

    /**
     * 草稿保存文章
     * @param article 文章实体
     * @return 保存后的文章实体
     */
    ArticlesPost saveDraftArticle(ArticlesPost article);

    /**
     * 搜索文章
     * @param keyword 搜索关键词
     * @param pageable 分页参数
     * @return 分页文章列表
     */
    Page<ArticlesPost> searchArticles(String keyword, Pageable pageable);

    /**
     * 批量删除文章
     * @param ids 文章ID列表
     */
    void batchDeleteArticles(List<Integer> ids);

    /**
     * 设置文章为公开
     * @param id 文章ID
     * @return 更新后的文章实体
     */
    ArticlesPost setArticlePublic(Integer id);

    /**
     * 设置文章审核通过
     * @param id 文章ID
     * @return 更新后的文章实体
     */
    ArticlesPost setArticlePassed(Integer id);

    /**
     * 拒绝文章
     * @param id 文章ID
     * @param reason 拒绝原因
     * @return 更新后的文章实体
     */
    ArticlesPost rejectArticle(Integer id, String reason);

}
