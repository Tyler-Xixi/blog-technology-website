package com.tyler.blog.service;

import com.tyler.blog.entity.ArticleCategory;
import java.util.List;

public interface ArticlesCategoryService {

    /**
     * 获取所有分类
     * @return 分类列表
     */
    List<ArticleCategory> getAllCategories();

    /**
     * 根据ID获取分类
     * @param id 分类ID
     * @return 分类实体
     */
    ArticleCategory getCategoryById(Integer id);

    /**
     * 根据名称获取分类
     * @param name 分类名称
     * @return 分类实体
     */
    ArticleCategory getCategoryByName(String name);

    /**
     * 根据URL标识获取分类
     * @param slug URL标识
     * @return 分类实体
     */
    ArticleCategory getCategoryBySlug(String slug);

    /**
     * 创建分类
     * @param articleCategory 分类实体
     * @return 创建后的分类实体
     */
    ArticleCategory createCategory(ArticleCategory articleCategory);

    /**
     * 更新分类
     * @param articleCategory 分类实体
     * @return 更新后的分类实体
     */
    ArticleCategory updateCategory(ArticleCategory articleCategory);

    /**
     * 删除分类
     * @param id 分类ID
     */
    void deleteCategory(Integer id);
}
