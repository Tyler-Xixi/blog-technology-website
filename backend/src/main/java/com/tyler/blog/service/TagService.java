package com.tyler.blog.service;

import com.tyler.blog.entity.Tag;
import java.util.List;

public interface TagService {

    /**
     * 获取所有标签
     * @return 标签列表
     */
    List<Tag> getAllTags();

    /**
     * 根据ID获取标签
     * @param id 标签ID
     * @return 标签实体
     */
    Tag getTagById(Integer id);

    /**
     * 根据名称获取标签
     * @param name 标签名称
     * @return 标签实体
     */
    Tag getTagByName(String name);

    /**
     * 根据URL标识获取标签
     * @param slug URL标识
     * @return 标签实体
     */
    Tag getTagBySlug(String slug);

    /**
     * 创建标签
     * @param tag 标签实体
     * @return 创建后的标签实体
     */
    Tag createTag(Tag tag);

    /**
     * 更新标签
     * @param tag 标签实体
     * @return 更新后的标签实体
     */
    Tag updateTag(Tag tag);

    /**
     * 删除标签
     * @param id 标签ID
     */
    void deleteTag(Integer id);

    /**
     * 批量获取标签
     * @param tagNames 标签名称列表
     * @return 标签列表
     */
    List<Tag> getTagsByNames(List<String> tagNames);

    /**
     * 增加标签使用次数
     * @param tagId 标签ID
     */
    void incrementTagCount(Integer tagId);

    /**
     * 减少标签使用次数
     * @param tagId 标签ID
     */
    void decrementTagCount(Integer tagId);
}
