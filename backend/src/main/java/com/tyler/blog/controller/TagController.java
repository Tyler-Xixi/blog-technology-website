package com.tyler.blog.controller;

import com.tyler.blog.entity.Tag;
import com.tyler.blog.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;
@RestController
@CrossOrigin(originPatterns = "*")
@RequestMapping("/api/tags")
public class TagController {

    @Autowired
    private TagService tagService;

    /**
     * 获取所有标签
     * @return 标签列表
     */
    @GetMapping
    public ResponseEntity<List<Tag>> getAllTags() {
        List<Tag> tags = tagService.getAllTags();
        return ResponseEntity.ok(tags);
    }

    /**
     * 根据ID获取标签
     * @param id 标签ID
     * @return 标签实体
     */
    @GetMapping("/{id}")
    public ResponseEntity<Tag> getTagById(@PathVariable Integer id) {
        Tag tag = tagService.getTagById(id);
        if (tag == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(tag);
    }

    /**
     * 批量获取标签
     * @param tagNames 标签名称列表
     * @return 标签列表
     */
    @PostMapping("/batch")
    public ResponseEntity<List<Tag>> getTagsByNames(@RequestBody List<String> tagNames) {
        try {
            System.out.println("接收到的标签名称列表: " + tagNames);
            // 确保tagNames不为null
            if (tagNames == null) {
                tagNames = new ArrayList<>();
            }
            List<Tag> tags = tagService.getTagsByNames(tagNames);
            System.out.println("处理后的标签列表: " + tags);
            return ResponseEntity.ok(tags);
        } catch (Exception e) {
            System.out.println("处理标签时出错: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
}

