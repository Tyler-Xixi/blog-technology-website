package com.tyler.blog.repository;

import com.tyler.blog.entity.FileLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileLikeRepository extends JpaRepository<FileLike, Long> {

    /**
     * 根据文件ID查找点赞
     * @param fileId 文件ID
     * @return 点赞列表
     */
    List<FileLike> findByFileId(Long fileId);

    /**
     * 根据用户ID查找点赞
     * @param userId 用户ID
     * @return 点赞列表
     */
    List<FileLike> findByUserId(Long userId);

    /**
     * 根据文件ID和用户ID查找点赞
     * @param fileId 文件ID
     * @param userId 用户ID
     * @return 点赞实体
     */
    FileLike findByFileIdAndUserId(Long fileId, Long userId);

    /**
     * 根据文件ID删除所有点赞
     * @param fileId 文件ID
     */
    void deleteByFileId(Long fileId);

    /**
     * 根据用户ID删除所有点赞
     * @param userId 用户ID
     */
    void deleteByUserId(Long userId);

    /**
     * 根据文件ID和用户ID删除点赞
     * @param fileId 文件ID
     * @param userId 用户ID
     */
    void deleteByFileIdAndUserId(Long fileId, Long userId);

    /**
     * 根据文件ID统计点赞数
     * @param fileId 文件ID
     * @return 点赞数量
     */
    @Query("SELECT COUNT(*) FROM FileLike fl WHERE fl.fileId = ?1")
    Integer countByFileId(Long fileId);

    /**
     * 根据用户ID获取文件ID列表
     * @param userId 用户ID
     * @return 文件ID列表
     */
    @Query("SELECT fl.fileId FROM FileLike fl WHERE fl.userId = ?1")
    List<Long> findFileIdsByUserId(Long userId);

}
