package com.tyler.blog.service.impl;

import java.util.List;

import com.tyler.blog.entity.FileCategory;
import com.tyler.blog.repository.FilecategorieRepository;
import com.tyler.blog.service.FileCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FileCategoryServiceImpl implements FileCategoryService {

    @Autowired
    private FilecategorieRepository fileCategoryRepository;

    @Override
    public List<FileCategory> getAllFileCategories() {
        return fileCategoryRepository.findAll();
    }

    @Override
    public FileCategory getFileCategoryById(Integer id) {
        return fileCategoryRepository.findById(id).orElse(null);
    }
   
}