package com.tyler.blog.repository;

import com.tyler.blog.entity.ArticleCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArticlesCategoryRepository extends JpaRepository<ArticleCategory, Integer> {

    /**
     * 根据名称查找分类
     * @param name 分类名称
     * @return 分类实体
     */
    ArticleCategory findByName(String name);

    /**
     * 根据URL标识查找分类
     * @param slug URL标识
     * @return 分类实体
     */
    ArticleCategory findBySlug(String slug);
}
