package com.tyler.blog.repository;

import com.tyler.blog.entity.ArticleTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleTagRepository extends JpaRepository<ArticleTag, Integer> {

    /**
     * 根据文章ID查找标签关联
     * @param articleId 文章ID
     * @return 标签关联列表
     */
    List<ArticleTag> findByArticleId(Integer articleId);

    /**
     * 根据标签ID查找文章关联
     * @param tagId 标签ID
     * @return 文章关联列表
     */
    List<ArticleTag> findByTagId(Integer tagId);

    /**
     * 根据文章ID和标签ID查找关联
     * @param articleId 文章ID
     * @param tagId 标签ID
     * @return 标签关联实体
     */
    ArticleTag findByArticleIdAndTagId(Integer articleId, Integer tagId);

    /**
     * 根据文章ID删除所有标签关联
     * @param articleId 文章ID
     */
    void deleteByArticleId(Integer articleId);

    /**
     * 根据标签ID删除所有文章关联
     * @param tagId 标签ID
     */
    void deleteByTagId(Integer tagId);

    /**
     * 根据文章ID获取标签ID列表
     * @param articleId 文章ID
     * @return 标签ID列表
     */
    @Query("SELECT at.tagId FROM ArticleTag at WHERE at.articleId = ?1")
    List<Integer> findTagIdsByArticleId(Integer articleId);

    /**
     * 根据标签ID获取文章ID列表
     * @param tagId 标签ID
     * @return 文章ID列表
     */
    @Query("SELECT at.articleId FROM ArticleTag at WHERE at.tagId = ?1")
    List<Integer> findArticleIdsByTagId(Integer tagId);
}
