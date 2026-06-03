package com.tyler.blog.controller;

import com.tyler.blog.entity.FileCategory;
import com.tyler.blog.service.FileCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;



@RestController
@RequestMapping("/fileCategories")
@CrossOrigin(origins = "*")
public class FileCategoryController{
    @Autowired
    private FileCategoryService fileCategoryService;

@GetMapping
public ResponseEntity<List<FileCategory>> getAllFileCategories() {
        List<FileCategory> fileCategories = fileCategoryService.getAllFileCategories();
        return ResponseEntity.ok(fileCategories);
    }

    /**
     * 根据ID获取分类
     * @param id 分类ID
     * @return 分类对象
     */
    @GetMapping("/{id}")
    public ResponseEntity<FileCategory> getFileCategoryById(@PathVariable Integer id) {
        FileCategory fileCategory = fileCategoryService.getFileCategoryById(id);
        if (fileCategory == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(fileCategory);
    }
}