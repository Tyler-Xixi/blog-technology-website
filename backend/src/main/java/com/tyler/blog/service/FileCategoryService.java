package com.tyler.blog.service;

import java.util.List;

import com.tyler.blog.entity.FileCategory;

public interface FileCategoryService {
    /**
     * 获取所有分类
     * @return 分类列表
     */
    List<FileCategory> getAllFileCategories();

     /**
     * 根据ID获取分类
     * @param id 分类ID
     * @return 分类对象
     */
    FileCategory getFileCategoryById(Integer id);
}
