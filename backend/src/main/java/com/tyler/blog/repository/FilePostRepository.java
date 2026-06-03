package com.tyler.blog.repository;

import com.tyler.blog.entity.FilesPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FilePostRepository extends JpaRepository<FilesPost, Long>, JpaSpecificationExecutor<FilesPost> {
    // 继承的 JpaRepository 已经提供了 findAll() 方法
    
    /**
     * 根据用户ID获取文件列表
     * @param userId 用户ID
     * @return 文件列表
     */
    List<FilesPost> findByUserId(Long userId);

        /**
     * 根据用户ID统计已发布的文件数量
     * @param userId 用户ID
     * @return 文件数量
     */
    @Query("SELECT COUNT(*) FROM FilesPost a WHERE a.userId = ?1 AND a.isPublic = true")
    Integer countPublishedFilesByUserId(Long userId);

    /**
     * 查找已公开且审核通过的文件
     * @return 文件列表
     */
    @Query("SELECT f FROM FilesPost f WHERE f.isPublic = true AND f.isPassed = 1")
    List<FilesPost> findByIsPublicTrueAndIsPassedTrue();

    /**
     * 分页查询所有文件
     * @param pageable 分页参数
     * @return 分页文件列表
     */
    Page<FilesPost> findAll(Pageable pageable);

}