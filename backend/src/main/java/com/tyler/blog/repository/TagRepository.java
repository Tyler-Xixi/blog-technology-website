package com.tyler.blog.repository;

import com.tyler.blog.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TagRepository extends JpaRepository<Tag, Integer> {

    /**
     * 根据名称查找标签
     * @param name 标签名称
     * @return 标签实体
     */
    Tag findByName(String name);

    /**
     * 根据URL标识查找标签
     * @param slug URL标识
     * @return 标签实体
     */
    Tag findBySlug(String slug);
}
