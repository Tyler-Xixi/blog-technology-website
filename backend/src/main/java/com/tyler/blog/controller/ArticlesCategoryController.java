package com.tyler.blog.controller;

import com.tyler.blog.entity.ArticleCategory;
import com.tyler.blog.service.ArticlesCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(originPatterns = "*")
public class ArticlesCategoryController {

    @Autowired
    private ArticlesCategoryService articlesCategoryService;

    /**
     * 获取所有分类
     * @return 分类列表
     */
    @GetMapping
    public ResponseEntity<List<ArticleCategory>> getAllCategories() {
        List<ArticleCategory> categories = articlesCategoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    /**
     * 根据ID获取分类
     * @param id 分类ID
     * @return 分类实体
     */
    @GetMapping("/{id}")
    public ResponseEntity<ArticleCategory> getCategoryById(@PathVariable Integer id) {
        ArticleCategory articleCategory = articlesCategoryService.getCategoryById(id);
        if (articleCategory == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(articleCategory);
    }

    /**
     * 创建分类
     * @param articleCategory 分类实体
     * @return 创建后的分类实体
     */
    @PostMapping
    public ResponseEntity<ArticleCategory> createCategory(@RequestBody ArticleCategory articleCategory) {
        ArticleCategory createdArticleCategory = articlesCategoryService.createCategory(articleCategory);
        return ResponseEntity.ok(createdArticleCategory);
    }

    /**
     * 更新分类
     * @param id 分类ID
     * @param articleCategory 分类实体
     * @return 更新后的分类实体
     */
    @PutMapping("/{id}")
    public ResponseEntity<ArticleCategory> updateCategory(@PathVariable Integer id, @RequestBody ArticleCategory articleCategory) {
        articleCategory.setId(id);
        ArticleCategory updatedArticleCategory = articlesCategoryService.updateCategory(articleCategory);
        return ResponseEntity.ok(updatedArticleCategory);
    }

    /**
     * 删除分类
     * @param id 分类ID
     * @return 响应状态
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Integer id) {
        articlesCategoryService.deleteCategory(id);
        return ResponseEntity.ok().build();
    }
}
