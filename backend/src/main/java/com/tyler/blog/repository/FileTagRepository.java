package com.tyler.blog.repository;

import com.tyler.blog.entity.FileTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileTagRepository extends JpaRepository<FileTag, Long> {

    /**
     * 根据文件ID查找标签关联
     * @param fileId 文件ID
     * @return 标签关联列表
     */
    List<FileTag> findByFileId(Long fileId);

    /**
     * 根据标签ID查找文件关联
     * @param tagId 标签ID
     * @return 文件关联列表
     */
    List<FileTag> findByTagId(Integer tagId);

    /**
     * 根据文件ID和标签ID查找关联
     * @param fileId 文件ID
     * @param tagId 标签ID
     * @return 标签关联实体
     */
    FileTag findByFileIdAndTagId(Long fileId, Integer tagId);

    /**
     * 根据文件ID删除所有标签关联
     * @param fileId 文件ID
     */
    void deleteByFileId(Long fileId);

    /**
     * 根据标签ID删除所有文件关联
     * @param tagId 标签ID
     */
    void deleteByTagId(Integer tagId);

    /**
     * 根据文件ID获取标签ID列表
     * @param fileId 文件ID
     * @return 标签ID列表
     */
    @Query("SELECT ft.tagId FROM FileTag ft WHERE ft.fileId = ?1")
    List<Integer> findTagIdsByFileId(Long fileId);

    /**
     * 根据标签ID获取文件ID列表
     * @param tagId 标签ID
     * @return 文件ID列表
     */
    @Query("SELECT ft.fileId FROM FileTag ft WHERE ft.tagId = ?1")
    List<Long> findFileIdsByTagId(Integer tagId);

}
