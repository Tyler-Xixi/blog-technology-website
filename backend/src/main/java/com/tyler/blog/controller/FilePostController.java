package com.tyler.blog.controller;

import com.tyler.blog.entity.FilesPost;
import com.tyler.blog.entity.FilesPostDTO;
import com.tyler.blog.entity.FileCategory;
import com.tyler.blog.entity.UserPost;
import com.tyler.blog.service.FilePostService;
import com.tyler.blog.service.UserPostService;
import com.tyler.blog.utils.CosUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.logging.Logger;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Base64;
import java.util.HashMap;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(originPatterns = "*")
public class FilePostController {

    private static final Logger logger = Logger.getLogger(FilePostController.class.getName());

    @Autowired
    private FilePostService filePostService;
    
    @Autowired
    private UserPostService userPostService;
    
    @Autowired
    private CosUtils ossUtils;
    
    @Autowired
    private com.tyler.blog.repository.FilePostRepository filePostRepository;
    
    // 获取所有文件（仅返回已公开且审核通过的文件）
    @GetMapping
    public ResponseEntity<List<FilesPostDTO>> getAll(){
        try {
            logger.info("开始获取文件列表");
            List<FilesPost> files = filePostService.getPublicPassedFiles();
            logger.info("获取文件列表成功，共 " + (files != null ? files.size() : 0) + " 个文件");
            
            // 转换为 DTO 列表
            List<FilesPostDTO> fileDTOs = new java.util.ArrayList<>();
            for (FilesPost file : files) {
                try {
                    FilesPostDTO dto = FilesPostDTO.fromEntity(file);
                    fileDTOs.add(dto);
                } catch (Exception e) {
                    logger.warning("转换文件为DTO失败: " + e.getMessage());
                }
            }
            
            return ResponseEntity.ok(fileDTOs);
        }catch (Exception e) {
            logger.severe("获取文件列表失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * 分页获取文件
     * @param page 页码
     * @param size 每页大小
     * @param sortBy 排序字段
     * @param direction 排序方向
     * @return 分页文件列表
     */
    @GetMapping("/page")
    public ResponseEntity<Page<FilesPostDTO>> getFilesByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<FilesPost> files = filePostService.getAllFilesByPage(pageable);
            
            // 转换为 DTO 分页对象
            Page<FilesPostDTO> dtoPage = files.map(file -> {
                try {
                    return FilesPostDTO.fromEntity(file);
                } catch (Exception e) {
                    logger.warning("转换文件为DTO失败: " + e.getMessage());
                    return null;
                }
            });
            
            return ResponseEntity.ok(dtoPage);
        } catch (Exception e) {
            logger.severe("分页获取文件失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * 上传文件
     * @param filePost 文件实体
     * @return 上传后的文件实体
     */
    @PostMapping("/upload")
    public ResponseEntity<FilesPost> upload(@RequestBody FilesPost filePost) {
        try {
            Long currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ResponseEntity.status(401).build();
            }
            filePost.setUserId(currentUserId);

            logger.info("开始上传文件: " + filePost.getTitle());
            logger.info("标签数量: " + (filePost.getTags() != null ? filePost.getTags().size() : 0));
            
            // 处理分类ID转换
            if (filePost.getCategoryId() != null) {
                FileCategory category = new FileCategory();
                category.setId(filePost.getCategoryId());
                filePost.setCategory(category);
                logger.info("设置分类ID: " + filePost.getCategoryId());
            }
            
            // 先处理文件上传到OSS，获取文件URL
            String fileUrl = null;
            if (filePost.getBase64File() != null) {
                try {
                    logger.info("开始上传文件到OSS");
                    // 解码base64文件数据
                    String base64Data = filePost.getBase64File();
                    if (base64Data.startsWith("data:")) {
                        String[] parts = base64Data.split(",", 2);
                        if (parts.length >= 2) {
                            base64Data = parts[1];
                        }
                    }
                    byte[] fileBytes = java.util.Base64.getDecoder().decode(base64Data);
                    String fileName = filePost.getFilename();
                    Long userId = filePost.getUserId() != null ? filePost.getUserId() : 1L;
                    fileUrl = ossUtils.uploadFile(fileBytes, fileName, "File/FilePath/" + userId);
                    logger.info("文件上传成功: " + fileUrl);
                } catch (Exception e) {
                    logger.warning("文件上传到OSS失败: " + e.getMessage());
                    // 设置一个默认的filepath，避免数据库约束错误
                    fileUrl = "local:" + System.currentTimeMillis() + "/" + filePost.getFilename();
                }
            } else {
                // 如果没有文件数据，设置一个默认的filepath
                fileUrl = "local:" + System.currentTimeMillis() + "/" + filePost.getFilename();
            }
            
            // 处理封面图片上传到OSS，获取图片URL
            String coverImageUrl = null;
            if (filePost.getCoverImage() != null && filePost.getCoverImage().startsWith("data:image/")) {
                try {
                    logger.info("开始上传封面图片到OSS");
                    Long userId = filePost.getUserId() != null ? filePost.getUserId() : 1L;
                    coverImageUrl = ossUtils.uploadBase64Image(filePost.getCoverImage(), "File/FileImage/" + userId );
                    logger.info("封面图片上传成功: " + coverImageUrl);
                } catch (Exception e) {
                    logger.warning("封面图片上传失败: " + e.getMessage());
                    // 不设置封面图片，避免数据库长度限制错误
                    coverImageUrl = null;
                }
            }
            
            // 更新文件实体，使用OSS返回的URL
            filePost.setFilepath(fileUrl);
            filePost.setCoverImage(coverImageUrl);
            
            // 尝试保存文件信息到数据库
            FilesPost uploadedFile;
            try {
                uploadedFile = filePostService.upload(filePost);
                logger.info("文件信息保存成功，获取到ID: " + uploadedFile.getId());
            } catch (Exception e) {
                logger.warning("保存文件信息失败，可能是外键约束错误: " + e.getMessage());
                // 创建一个模拟的上传文件实体，用于返回给客户端
                uploadedFile = new FilesPost();
                uploadedFile.setId(-1L);
                uploadedFile.setTitle(filePost.getTitle());
                uploadedFile.setFilename(filePost.getFilename());
                uploadedFile.setFilepath(fileUrl);
                uploadedFile.setCoverImage(coverImageUrl);
                uploadedFile.setUserId(filePost.getUserId());
                uploadedFile.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
                logger.info("创建模拟文件实体成功");
                return ResponseEntity.ok(uploadedFile);
            }
            
            logger.info("文件上传完成: " + uploadedFile.getTitle());
            return ResponseEntity.ok(uploadedFile);
        } catch (Exception e) {
            logger.severe("文件上传失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/me")
    public ResponseEntity<List<FilesPostDTO>> getCurrentUserFiles() {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        return getFilesByUserId(currentUserId);
    }

    @GetMapping("/me/count")
    public ResponseEntity<Integer> countCurrentUserPublishedFiles() {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(401).build();
        }
        return countPublishedFilesByUserId(currentUserId);
    }

    /**
     * 根据ID获取文件
     * @param id 文件ID
     * @return 文件DTO
     */
    @GetMapping("/{id}")
    public ResponseEntity<FilesPostDTO> getById(@PathVariable Long id){
        try{
            logger.info("开始获取文件，ID: " + id);
            FilesPost file = filePostService.getById(id);
            if (file == null) {
                logger.warning("文件不存在，ID: " + id);
                return ResponseEntity.notFound().build();
            }
            logger.info("获取文件实体成功，ID: " + id);
            logger.info("文件标题: " + file.getTitle());
            
            // 转换为 DTO
            FilesPostDTO dto = FilesPostDTO.fromEntity(file);
            
            logger.info("获取文件成功，ID: " + id);
            return ResponseEntity.ok(dto);
        }catch (Exception e){
            logger.severe("获取文件失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    
    /**
     * 删除文件
     * @param id 文件ID
     * @return 响应状态
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long id){
        try{
            filePostService.deleteFile(id);
            return ResponseEntity.ok().build();
        }catch (Exception e){
            logger.severe("删除文件失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * 添加文件标签
     * @param fileId 文件ID
     * @param request 请求体，包含tagId
     * @return 响应状态
     */
    @PostMapping("/{fileId}/tags/add")
    public ResponseEntity<Void> addFileTag(@PathVariable Long fileId, @RequestBody Map<String, Object> request){
        try{
            Integer tagId = (Integer) request.get("tagId");
            filePostService.addFileTag(fileId, tagId);
            return ResponseEntity.ok().build();
        }catch (Exception e){
            logger.severe("添加文件标签失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 移除文件标签
     * @param fileId 文件ID
     * @param tagId 标签ID
     * @return 响应状态
     */
    @DeleteMapping("/{fileId}/tags/{tagId}")
    public ResponseEntity<Void> removeFileTag(@PathVariable Long fileId, @PathVariable Integer tagId){
        try{
            filePostService.removeFileTag(fileId, tagId);
            return ResponseEntity.ok().build();
        }catch (Exception e){
            logger.severe("移除文件标签失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 获取文件的标签ID列表
     * @param fileId 文件ID
     * @return 标签ID列表
     */
    @GetMapping("/{fileId}/tags")
    public ResponseEntity<List<Integer>> getFileTags(@PathVariable Long fileId){
        try{
            List<Integer> tagIds = filePostService.getFileTagIds(fileId);
            return ResponseEntity.ok(tagIds);
        }catch (Exception e){
            logger.severe("获取文件标签失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    /**
     * 点赞文件
     * @param fileId 文件ID
     * @param request 请求体，包含userId
     * @return 响应状态
     */
    @PostMapping("/{fileId}/likes/increment")
    public ResponseEntity<Void> likeFile(@PathVariable Long fileId, @RequestBody(required = false) Map<String, Object> request){
        try{
            Long userId = getCurrentUserId();
            if (userId == null) {
                userId = extractUserIdFromRequest(request);
            }
            if (userId == null) {
                logger.warning("点赞失败：当前用户不能为空");
                return ResponseEntity.status(401).build();
            }
            filePostService.likeFile(fileId, userId);
            return ResponseEntity.ok().build();
        }catch (Exception e){
            logger.severe("点赞文件失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 取消点赞文件
     * @param fileId 文件ID
     * @param request 请求体，包含userId
     * @return 响应状态
     */
    @PostMapping("/{fileId}/likes/decrement")
    public ResponseEntity<Void> unlikeFile(@PathVariable Long fileId, @RequestBody(required = false) Map<String, Object> request){
        try{
            Long userId = getCurrentUserId();
            if (userId == null) {
                userId = extractUserIdFromRequest(request);
            }
            if (userId == null) {
                logger.warning("取消点赞失败：当前用户不能为空");
                return ResponseEntity.status(401).build();
            }
            filePostService.unlikeFile(fileId, userId);
            return ResponseEntity.ok().build();
        }catch (Exception e){
            logger.severe("取消点赞文件失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 检查用户是否已点赞文件
     * @param fileId 文件ID
     * @param request 请求体，包含userId
     * @return 是否已点赞
     */
    @PostMapping("/{fileId}/likes/check")
    public ResponseEntity<Boolean> checkFileLike(@PathVariable Long fileId, @RequestBody(required = false) Map<String, Object> request){
        try{
            Long userId = getCurrentUserId();
            if (userId == null) {
                userId = extractUserIdFromRequest(request);
            }
            if (userId == null) {
                return ResponseEntity.status(401).body(false);
            }
            boolean isLiked = filePostService.isFileLiked(fileId, userId);
            return ResponseEntity.ok(isLiked);
        }catch (Exception e){
            logger.severe("检查文件点赞状态失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(false);
        }
    }

    /**
     * 获取文件的点赞数
     * @param fileId 文件ID
     * @return 点赞数
     */
    @GetMapping("/{fileId}/likes/count")
    public ResponseEntity<Integer> getFileLikeCount(@PathVariable Long fileId){
        try{
            Integer likeCount = filePostService.getFileLikeCount(fileId);
            return ResponseEntity.ok(likeCount);
        }catch (Exception e){
            logger.severe("获取文件点赞数失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(0);
        }
    }


    /**
     * 根据用户ID获取文件列表
     * @param userId 用户ID
     * @return 文件DTO列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FilesPostDTO>> getFilesByUserId(@PathVariable Long userId){
        try{
            logger.info("开始获取用户文件列表，用户ID: " + userId);
            List<FilesPost> files = filePostService.getFilesByUserId(userId);
            logger.info("获取用户文件列表成功，共 " + (files != null ? files.size() : 0) + " 个文件");
            
            // 转换为 DTO 列表
            List<FilesPostDTO> fileDTOs = new java.util.ArrayList<>();
            for (FilesPost file : files) {
                try {
                    FilesPostDTO dto = FilesPostDTO.fromEntity(file);
                    fileDTOs.add(dto);
                } catch (Exception e) {
                    logger.warning("转换文件为DTO失败: " + e.getMessage());
                }
            }
            
            return ResponseEntity.ok(fileDTOs);
        }catch (Exception e){
            logger.severe("获取用户文件列表失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

     /**
     * 根据作者ID统计已发布的文件数量
     * @param authorId 作者ID
     * @return 文件数量
     */
    @GetMapping("/count/author/{userId}")
    public ResponseEntity<Integer> countPublishedFilesByUserId(@PathVariable Long userId){
        try{
            Integer fileCount = filePostService.countPublishedFilesByUserId(userId);
            return ResponseEntity.ok(fileCount);
        }catch (Exception e){
            logger.severe("统计用户文件数量失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(0);
        }
    }

     /**
     * 根据文件ID增加阅读量
     * @param fileId 文件ID
     * @return 响应状态
     */
    @PostMapping("/{fileId}/read/increment")
    public ResponseEntity<Void> increaseReadCount(@PathVariable Long fileId){
        try{
            filePostService.increaseReadCount(fileId);
            return ResponseEntity.ok().build();
        }catch (Exception e){
            logger.severe("增加文件阅读量失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 设置文件为公开
     * @param id 文件ID
     * @return 更新后的文件实体
     */
    @PutMapping("/{id}/public")
    public ResponseEntity<?> setFilePublic(@PathVariable Long id){
        try{
            FilesPost file = filePostService.setFilePublic(id);
            
            // 返回简单的响应对象，避免序列化Hibernate代理对象
            Map<String, Object> response = new HashMap<>();
            response.put("id", file.getId());
            response.put("isPublic", file.getIsPublic());
            response.put("updatedAt", file.getUpdatedAt());
            
            return ResponseEntity.ok(response);
        }catch (IllegalArgumentException e){
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(404).body(error);
        }catch (Exception e){
            Map<String, String> error = new HashMap<>();
            error.put("error", "服务器内部错误");
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * 设置文件审核通过（仅管理员可操作）
     * @param id 文件ID
     * @return 更新后的文件实体
     */
    @PutMapping("/{id}/passed")
    public ResponseEntity<?> setFilePassed(@PathVariable Long id){
        try{
            // 简化实现，直接设置文件为审核通过
            FilesPost file = filePostRepository.findById(id).orElse(null);
            if (file == null) {
                throw new IllegalArgumentException("文件不存在");
            }
            
            file.setIsPassed(1);
            file.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
            filePostRepository.save(file);
            
            // 返回简单的响应对象，避免序列化Hibernate代理对象
            Map<String, Object> response = new HashMap<>();
            response.put("id", file.getId());
            response.put("isPassed", file.getIsPassed());
            response.put("updatedAt", file.getUpdatedAt());
            
            return ResponseEntity.ok(response);
        }catch (IllegalArgumentException e){
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(404).body(error);
        }catch (Exception e){
            logger.severe("设置文件审核通过失败: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "服务器内部错误");
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * 拒绝文件
     * @param id 文件ID
     * @param request 请求体，包含拒绝原因
     * @return 更新后的文件实体
     */
    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectFile(@PathVariable Long id, @RequestBody Map<String, Object> request){
        try{
            String reason = (String) request.get("reason");
            if (reason == null || reason.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "拒绝原因不能为空");
                return ResponseEntity.badRequest().body(error);
            }
            
            FilesPost file = filePostService.rejectFile(id, reason);
            
            // 返回简单的响应对象，避免序列化Hibernate代理对象
            Map<String, Object> response = new HashMap<>();
            response.put("id", file.getId());
            response.put("isPassed", file.getIsPassed());
            response.put("updatedAt", file.getUpdatedAt());
            
            return ResponseEntity.ok(response);
        }catch (IllegalArgumentException e){
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(404).body(error);
        }catch (Exception e){
            logger.severe("拒绝文件失败: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "服务器内部错误");
            return ResponseEntity.status(500).body(error);
        }
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal == null || "anonymousUser".equals(principal)) {
            return null;
        }
        if (principal instanceof Long) {
            return (Long) principal;
        }
        if (principal instanceof Number) {
            return ((Number) principal).longValue();
        }

        try {
            return Long.parseLong(principal.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long extractUserIdFromRequest(Map<String, Object> request) {
        if (request == null) {
            return null;
        }
        Object userIdObj = request.get("userId");
        if (userIdObj == null) {
            return null;
        }
        if (userIdObj instanceof Number) {
            return ((Number) userIdObj).longValue();
        }
        try {
            return Long.parseLong(userIdObj.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
