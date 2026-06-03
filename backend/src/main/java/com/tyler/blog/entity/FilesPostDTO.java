package com.tyler.blog.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.sql.Timestamp;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class FilesPostDTO {

    /**
     * 文件ID
     */
    private Long id;

    /**
     * 上传用户ID
     */
    private Long userId;

    /**
     * 文件标题
     */
    private String title;

    /**
     * 文件名
     */
    private String filename;

    /**
     * 文件存储路径
     */
    private String filepath;

    /**
     * 封面图片
     */
    private String coverImage;

    /**
     * 文件类型（扩展名）
     */
    private String filetype;

    /**
     * 文件大小（字节）
     */
    private Long filesize;

    /**
     * 文件描述
     */
    private String description;

    /**
     * 下载次数
     */
    private Integer downloadCount;

    /**
     * 查看次数
     */
    private Integer viewCount;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 分类ID
     */
    private Integer categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 标签数量
     */
    private Integer tagCount;

    /**
     * 标签ID列表
     */
    private List<Integer> tagIds;

    /**
     * 标签名称列表
     */
    private List<String> tagNames;

    /**
     * 是否公开
     */
    private Boolean isPublic;

    /**
     * 是否原创
     */
    private Boolean isOriginal;

    /**
     * 是否通过：0未审核 1审核通过 2审核拒绝
     */
    private Integer isPassed;

    /**
     * 创建时间
     */
    private Timestamp createdAt;

    /**
     * 更新时间
     */
    private Timestamp updatedAt;

    /**
     * 发布时间
     */
    private Timestamp publishedAt;

    // Getter 和 Setter 方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getFilepath() {
        return filepath;
    }

    public void setFilepath(String filepath) {
        this.filepath = filepath;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public String getFiletype() {
        return filetype;
    }

    public void setFiletype(String filetype) {
        this.filetype = filetype;
    }

    public Long getFilesize() {
        return filesize;
    }

    public void setFilesize(Long filesize) {
        this.filesize = filesize;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDownloadCount() {
        return downloadCount;
    }

    public void setDownloadCount(Integer downloadCount) {
        this.downloadCount = downloadCount;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Integer getTagCount() {
        return tagCount;
    }

    public void setTagCount(Integer tagCount) {
        this.tagCount = tagCount;
    }

    public List<Integer> getTagIds() {
        return tagIds;
    }

    public void setTagIds(List<Integer> tagIds) {
        this.tagIds = tagIds;
    }

    public List<String> getTagNames() {
        return tagNames;
    }

    public void setTagNames(List<String> tagNames) {
        this.tagNames = tagNames;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Boolean getIsOriginal() {
        return isOriginal;
    }

    public void setIsOriginal(Boolean isOriginal) {
        this.isOriginal = isOriginal;
    }

    public Integer getIsPassed() {
        return isPassed;
    }

    public void setIsPassed(Integer isPassed) {
        this.isPassed = isPassed;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Timestamp getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(Timestamp publishedAt) {
        this.publishedAt = publishedAt;
    }

    /**
     * 从 FilesPost 实体构建 FilesPostDTO
     * @param file FilesPost 实体
     * @return FilesPostDTO 对象
     */
    public static FilesPostDTO fromEntity(FilesPost file) {
        FilesPostDTO dto = new FilesPostDTO();
        dto.setId(file.getId());
        dto.setUserId(file.getUserId());
        dto.setTitle(file.getTitle());
        dto.setFilename(file.getFilename());
        dto.setFilepath(file.getFilepath());
        dto.setCoverImage(file.getCoverImage());
        dto.setFiletype(file.getFiletype());
        dto.setFilesize(file.getFilesize());
        dto.setDescription(file.getDescription());
        dto.setDownloadCount(file.getDownloadCount());
        dto.setViewCount(file.getViewCount());
        dto.setLikeCount(file.getLikeCount());
        dto.setTagCount(file.getTagCount());
        dto.setIsPublic(file.getIsPublic());
        dto.setIsOriginal(file.getIsOriginal());
        dto.setIsPassed(file.getIsPassed());
        dto.setCreatedAt(file.getCreatedAt());
        dto.setUpdatedAt(file.getUpdatedAt());
        dto.setPublishedAt(file.getPublishedAt());

        // 处理分类信息
        if (file.getCategory() != null) {
            dto.setCategoryId(file.getCategory().getId());
            dto.setCategoryName(file.getCategory().getName());
        }

        // 处理标签信息
        if (file.getTags() != null && !file.getTags().isEmpty()) {
            List<Integer> tagIds = new java.util.ArrayList<>();
            List<String> tagNames = new java.util.ArrayList<>();
            for (Tag tag : file.getTags()) {
                tagIds.add(tag.getId());
                tagNames.add(tag.getName());
            }
            dto.setTagIds(tagIds);
            dto.setTagNames(tagNames);
        }

        return dto;
    }
}