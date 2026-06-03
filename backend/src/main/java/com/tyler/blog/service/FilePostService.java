package com.tyler.blog.service;

import com.tyler.blog.entity.FilesPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FilePostService {
    // 获取所有文件的信息
    List<FilesPost> getAll();

    /**
     * 获取所有公开且审核通过的文件
     * @return 公开且审核通过的文件列表
     */
    List<FilesPost> getPublicPassedFiles();

    /**
     * 分页获取所有文件
     * @param pageable 分页参数
     * @return 分页文件列表
     */
    Page<FilesPost> getAllFilesByPage(Pageable pageable);

    /**
     * 上传文件到OSS
     * @param file 文件
     * @return OSS文件URL
     */
    String uploadFileToOSS(MultipartFile file);

    /**
     * 上传文件
     * @param filePost 文件实体
     * @return 上传后的文件实体
     */
    FilesPost upload(FilesPost filePost);

    /**
     * 根据ID获取文件
     * @param id 文件ID
     * @return 文件实体
     */
    FilesPost getById(Long id);

    /**
     * 添加文件标签
     * @param fileId 文件ID
     * @param tagId 标签ID
     */
    void addFileTag(Long fileId, Integer tagId);

    /**
     * 移除文件标签
     * @param fileId 文件ID
     * @param tagId 标签ID
     */
    void removeFileTag(Long fileId, Integer tagId);

    /**
     * 获取文件的标签ID列表
     * @param fileId 文件ID
     * @return 标签ID列表
     */
    List<Integer> getFileTagIds(Long fileId);

    /**
     * 点赞文件
     * @param fileId 文件ID
     * @param userId 用户ID
     */
    void likeFile(Long fileId, Long userId);

    /**
     * 取消点赞文件
     * @param fileId 文件ID
     * @param userId 用户ID
     */
    void unlikeFile(Long fileId, Long userId);

    /**
     * 检查用户是否已点赞文件
     * @param fileId 文件ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    boolean isFileLiked(Long fileId, Long userId);

    /**
     * 获取文件的点赞数
     * @param fileId 文件ID
     * @return 点赞数
     */
    Integer getFileLikeCount(Long fileId);

    /**
     * 删除文件
     * @param id 文件ID
     */
    void deleteFile(Long id);

    /**
     * 根据用户ID获取文件列表
     * @param userId 用户ID
     * @return 文件列表
     */
    List<FilesPost> getFilesByUserId(Long userId);

       /**
     * 根据用户ID统计已发布的文件数量
     * @param userId 用户ID
     * @return 文件数量
     */
    Integer countPublishedFilesByUserId(Long userId);

      /**
     * 根据文件ID增加阅读量
     * @param fileId 文件ID
     */
    void increaseReadCount(Long fileId);

    /**
     * 设置文件为公开
     * @param id 文件ID
     * @return 更新后的文件实体
     * @throws IllegalArgumentException 文件不存在
     */
    FilesPost setFilePublic(Long id);

    /**
     * 设置文件审核通过（仅管理员可操作）
     * @param id 文件ID
     * @param currentUserId 当前用户ID
     * @param isAdmin 是否为管理员
     * @return 更新后的文件实体
     * @throws IllegalArgumentException 文件不存在
     * @throws SecurityException 无权限操作
     */
    FilesPost setFilePassed(Long id, Long currentUserId, boolean isAdmin);

    /**
     * 拒绝文件
     * @param id 文件ID
     * @param reason 拒绝原因
     * @return 更新后的文件实体
     */
    FilesPost rejectFile(Long id, String reason);

}