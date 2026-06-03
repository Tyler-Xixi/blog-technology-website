package com.tyler.blog.service.impl;

import com.tyler.blog.entity.FileLike;
import com.tyler.blog.entity.FileTag;
import com.tyler.blog.entity.FilesPost;
import com.tyler.blog.repository.FileLikeRepository;
import com.tyler.blog.repository.FilePostRepository;
import com.tyler.blog.repository.FileTagRepository;
import com.tyler.blog.service.FilePostService;
import com.tyler.blog.service.ArticleLogService;
import com.tyler.blog.service.MessageService;
import com.tyler.blog.utils.CosUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Service
public class FilePostServiceImpl implements FilePostService {
    @Autowired
    private FilePostRepository filePostRepository;
    
    @Autowired
    private FileTagRepository fileTagRepository;
    
    @Autowired
    private FileLikeRepository fileLikeRepository;
    
    @Autowired
    private CosUtils ossUtils;

    @Autowired
    private ArticleLogService articleLogService;

    @Autowired
    private MessageService messageService;
    
    /**
     * 上传文件到OSS
     * @param file 文件
     * @return OSS文件URL
     */
    @Override
    public String uploadFileToOSS(MultipartFile file) {
        try {
            byte[] fileBytes = file.getBytes();
            String fileName = file.getOriginalFilename();
            String fileUrl = ossUtils.uploadFile(fileBytes, fileName, "File/FilePath");
            return fileUrl;
        } catch (Exception e) {
            throw new RuntimeException("文件上传到OSS失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取所有文件的信息
     * @return 文件列表
     */
    @Override
    public List<FilesPost> getAll() {
        return filePostRepository.findAll();
    }

    @Override
    public List<FilesPost> getPublicPassedFiles() {
        return filePostRepository.findByIsPublicTrueAndIsPassedTrue();
    }

    @Override
    public Page<FilesPost> getAllFilesByPage(Pageable pageable) {
        return filePostRepository.findAll(pageable);
    }

    /**
     * 上传文件
     * @param filePost 文件实体
     * @return 上传后的文件实体
     */
    @Override
    public FilesPost upload(FilesPost filePost) {
        filePost.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        
        // 设置发布时间：如果 isPublic 为 true，则设置 publishedAt 为当前时间
        if (Boolean.TRUE.equals(filePost.getIsPublic())) {
            filePost.setPublishedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        }
        
        if (filePost.getTags() != null) {
            filePost.setTagCount(filePost.getTags().size());
        }
        FilesPost savedFile = filePostRepository.save(filePost);
            articleLogService.logFileAction(
                savedFile.getId().intValue(),
                savedFile.getTitle(),
                savedFile.getUserId(),
                null,
                "FILE_UPLOAD",
                "上传了文件"
            );
        return savedFile;
    }

    /**
     * 根据ID获取文件
     * @param id 文件ID
     * @return 文件实体
     */
    @Override
    public FilesPost getById(Long id) {
        return filePostRepository.findById(id).orElse(null);
    }

    /**
     * 添加文件标签
     * @param fileId 文件ID
     * @param tagId 标签ID
     */
    @Override
    @Transactional
    public void addFileTag(Long fileId, Integer tagId) {
        // 检查文件是否存在
        FilesPost file = filePostRepository.findById(fileId).orElse(null);
        if (file == null) {
            throw new IllegalArgumentException("文件不存在");
        }
        
        // 检查标签是否已存在
        FileTag existingTag = fileTagRepository.findByFileIdAndTagId(fileId, tagId);
        if (existingTag == null) {
            // 创建新的标签关联
            FileTag fileTag = new FileTag();
            fileTag.setFileId(fileId);
            fileTag.setTagId(tagId);
            fileTagRepository.save(fileTag);
        }
    }

    /**
     * 移除文件标签
     * @param fileId 文件ID
     * @param tagId 标签ID
     */
    @Override
    @Transactional
    public void removeFileTag(Long fileId, Integer tagId) {
        FileTag fileTag = fileTagRepository.findByFileIdAndTagId(fileId, tagId);
        if (fileTag != null) {
            fileTagRepository.delete(fileTag);
        }
    }

    /**
     * 获取文件的标签ID列表
     * @param fileId 文件ID
     * @return 标签ID列表
     */
    @Override
    public List<Integer> getFileTagIds(Long fileId) {
        return fileTagRepository.findTagIdsByFileId(fileId);
    }

    /**
     * 点赞文件
     * @param fileId 文件ID
     * @param userId 用户ID
     */
    @Override
    @Transactional
    public void likeFile(Long fileId, Long userId) {
        FilesPost file = filePostRepository.findById(fileId).orElse(null);
        if (file == null) {
            throw new IllegalArgumentException("文件不存在");
        }
        
        FileLike existingLike = fileLikeRepository.findByFileIdAndUserId(fileId, userId);
        if (existingLike == null) {
            FileLike fileLike = new FileLike();
            fileLike.setFileId(fileId);
            fileLike.setUserId(userId);
            fileLikeRepository.save(fileLike);
            
            Integer likeCount = file.getLikeCount() == null ? 0 : file.getLikeCount();
            file.setLikeCount(likeCount + 1);
            filePostRepository.save(file);
            
            if (Boolean.TRUE.equals(file.getIsPublic())) {
                articleLogService.logFileAction(
                    fileId.intValue(),
                    file.getTitle(),
                    userId,
                    null,
                    "FILE_LIKE",
                    "点赞了文件"
                );
            }
        }
    }

    /**
     * 取消点赞文件
     * @param fileId 文件ID
     * @param userId 用户ID
     */
    @Override
    @Transactional
    public void unlikeFile(Long fileId, Long userId) {
        FileLike fileLike = fileLikeRepository.findByFileIdAndUserId(fileId, userId);
        if (fileLike != null) {
            // 删除点赞
            fileLikeRepository.delete(fileLike);
            
            // 更新文件的点赞数
            FilesPost file = filePostRepository.findById(fileId).orElse(null);
            if (file != null) {
                Integer likeCount = file.getLikeCount() == null ? 0 : file.getLikeCount();
                if (likeCount > 0) {
                    file.setLikeCount(likeCount - 1);
                    filePostRepository.save(file);
                }
            }
        }
    }

    /**
     * 检查用户是否已点赞文件
     * @param fileId 文件ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    @Override
    public boolean isFileLiked(Long fileId, Long userId) {
        FileLike fileLike = fileLikeRepository.findByFileIdAndUserId(fileId, userId);
        return fileLike != null;
    }

    /**
     * 获取文件的点赞数
     * @param fileId 文件ID
     * @return 点赞数
     */
    @Override
    public Integer getFileLikeCount(Long fileId) {
        return fileLikeRepository.countByFileId(fileId);
    }

    /**
     * 删除文件
     * @param id 文件ID
     */
    @Override
    @Transactional
    public void deleteFile(Long id) {
        FilesPost file = filePostRepository.findById(id).orElse(null);
        if (file != null) {
            // 删除 COS 中的文件
            if (file.getFilepath() != null && file.getFilepath().contains(".myqcloud.com/")) {
                try {
                    String objectName = extractObjectNameFromUrl(file.getFilepath());
                    if (objectName != null) {
                        ossUtils.deleteFile(objectName);
                        System.out.println("删除 COS 文件成功: " + objectName);
                    }
                } catch (Exception e) {
                    System.out.println("删除 COS 文件失败: " + e.getMessage());
                }
            }
            
            // 删除 COS 中的封面图片
            if (file.getCoverImage() != null && file.getCoverImage().contains(".myqcloud.com/")) {
                try {
                    String objectName = extractObjectNameFromUrl(file.getCoverImage());
                    if (objectName != null) {
                        ossUtils.deleteFile(objectName);
                        System.out.println("删除 COS 封面图片成功: " + objectName);
                    }
                } catch (Exception e) {
                    System.out.println("删除 COS 封面图片失败: " + e.getMessage());
                }
            }
        }
        
        filePostRepository.deleteById(id);
    }
    
    private String extractObjectNameFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        int index = url.indexOf(".myqcloud.com/");
        if (index == -1) {
            return null;
        }
        return url.substring(index + ".myqcloud.com/".length());
    }

    /**
     * 根据用户ID获取文件列表
     * @param userId 用户ID
     * @return 文件列表
     */
    @Override
    public List<FilesPost> getFilesByUserId(Long userId) {
        return filePostRepository.findByUserId(userId);
    }

     /**
     * 根据用户ID统计已发布的文件数量
     * @param userId 用户ID
     * @return 文件数量
     */
    @Override
    public Integer countPublishedFilesByUserId(Long userId) {
        return filePostRepository.countPublishedFilesByUserId(userId);
    }

    /**
     * 根据文件ID增加阅读量
     * @param fileId 文件ID
     */
    @Override
    @Transactional
    public void increaseReadCount(Long fileId) {
        FilesPost file = filePostRepository.findById(fileId).orElse(null);
        if (file != null) {
            Integer readCount = file.getViewCount() == null ? 0 : file.getViewCount();
            file.setViewCount(readCount + 1);
            filePostRepository.save(file);
        }
    }

    @Override
    @Transactional
    public FilesPost setFilePublic(Long id) {
        FilesPost file = filePostRepository.findById(id).orElse(null);
        if (file == null) {
            throw new IllegalArgumentException("文件不存在");
        }
        
        file.setIsPublic(true);
        file.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        
        if (file.getPublishedAt() == null) {
            file.setPublishedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        }
        
        FilesPost savedFile = filePostRepository.save(file);
          articleLogService.logFileAction(
            savedFile.getId().intValue(),
            savedFile.getTitle(),
            savedFile.getUserId(),
            null,
            "PUBLIC",
            "公开了文件"
        );
        
        return savedFile;
    }

    @Override
    @Transactional
    public FilesPost setFilePassed(Long id, Long currentUserId, boolean isAdmin) {
        if (!isAdmin) {
            throw new SecurityException("无权限审核文件");
        }
        
        FilesPost file = filePostRepository.findById(id).orElse(null);
        if (file == null) {
            throw new IllegalArgumentException("文件不存在");
        }
        
        file.setIsPassed(1);
        file.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        FilesPost savedFile = filePostRepository.save(file);
        
        // 发送审核通过消息给用户
        if (file.getUserId() != null) {
            String content = "您的文件《" + file.getTitle() + "》已通过审核"; 
            messageService.sendMessage(file.getUserId(), id.intValue(), "FILE", content);
        }      
        return savedFile;
    }

    @Override
    @Transactional
    public FilesPost rejectFile(Long id, String reason) {
        FilesPost file = filePostRepository.findById(id).orElse(null);
        if (file == null) {
            throw new IllegalArgumentException("文件不存在");
        }
        
        // 设置文件为拒绝状态
        file.setIsPassed(2);
        file.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        FilesPost savedFile = filePostRepository.save(file);
        
        // 发送拒绝消息给用户
        if (file.getUserId() != null) {
            String content = "您的文件《" + file.getTitle() + "》被拒绝，原因：" + reason;
            messageService.sendMessage(file.getUserId(), id.intValue(), "FILE", content);
        }
        return savedFile;
    }

}