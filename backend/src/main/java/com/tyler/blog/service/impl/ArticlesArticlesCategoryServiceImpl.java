package com.tyler.blog.service.impl;

import com.tyler.blog.entity.ArticleCategory;
import com.tyler.blog.repository.ArticlesCategoryRepository;
import com.tyler.blog.service.ArticlesCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticlesArticlesCategoryServiceImpl implements ArticlesCategoryService {

    @Autowired
    private ArticlesCategoryRepository articlesCategoryRepository;

    @Override
    public List<ArticleCategory> getAllCategories() {
        return articlesCategoryRepository.findAll();
    }

    @Override
    public ArticleCategory getCategoryById(Integer id) {
        return articlesCategoryRepository.findById(id).orElse(null);
    }

    @Override
    public ArticleCategory getCategoryByName(String name) {
        return articlesCategoryRepository.findByName(name);
    }

    @Override
    public ArticleCategory getCategoryBySlug(String slug) {
        return articlesCategoryRepository.findBySlug(slug);
    }

    @Override
    public ArticleCategory createCategory(ArticleCategory articleCategory) {
        return articlesCategoryRepository.save(articleCategory);
    }

    @Override
    public ArticleCategory updateCategory(ArticleCategory articleCategory) {
        return articlesCategoryRepository.save(articleCategory);
    }

    @Override
    public void deleteCategory(Integer id) {
        articlesCategoryRepository.deleteById(id);
    }
}
