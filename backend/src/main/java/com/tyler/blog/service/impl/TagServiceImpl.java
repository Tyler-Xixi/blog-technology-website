package com.tyler.blog.service.impl;

import com.tyler.blog.entity.Tag;
import com.tyler.blog.repository.TagRepository;
import com.tyler.blog.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TagServiceImpl implements TagService {

    @Autowired
    private TagRepository tagRepository;

    @Override
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    @Override
    public Tag getTagById(Integer id) {
        return tagRepository.findById(id).orElse(null);
    }

    @Override
    public Tag getTagByName(String name) {
        return tagRepository.findByName(name);
    }

    @Override
    public Tag getTagBySlug(String slug) {
        return tagRepository.findBySlug(slug);
    }

    @Override
    public Tag createTag(Tag tag) {
        return tagRepository.save(tag);
    }

    @Override
    public Tag updateTag(Tag tag) {
        return tagRepository.save(tag);
    }

    @Override
    public void deleteTag(Integer id) {
        tagRepository.deleteById(id);
    }

    @Override
    public List<Tag> getTagsByNames(List<String> tagNames) {
        List<Tag> tags = new ArrayList<>();
        if (tagNames == null || tagNames.isEmpty()) {
            return tags;
        }
        for (String name : tagNames) {
            if (name == null || name.trim().isEmpty()) {
                continue;
            }
            String trimmedName = name.trim();
            Tag tag = tagRepository.findByName(trimmedName);
            if (tag == null) {
                // 如果标签不存在，创建新标签
                tag = new Tag();
                tag.setName(trimmedName);
                tag.setSlug(trimmedName.toLowerCase().replaceAll("\\s+", "-"));
                tag.setCount(0);
                tag = tagRepository.save(tag);
            }
            tags.add(tag);
        }
        return tags;
    }

    @Override
    public void incrementTagCount(Integer tagId) {
        Tag tag = tagRepository.findById(tagId).orElse(null);
        if (tag != null) {
            tag.setCount(tag.getCount() + 1);
            tagRepository.save(tag);
        }
    }

    @Override
    public void decrementTagCount(Integer tagId) {
        Tag tag = tagRepository.findById(tagId).orElse(null);
        if (tag != null && tag.getCount() > 0) {
            tag.setCount(tag.getCount() - 1);
            tagRepository.save(tag);
        }
    }
}
