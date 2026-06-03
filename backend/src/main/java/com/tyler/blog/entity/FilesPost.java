package com.tyler.blog.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "files")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FilesPost {

    /**
     * 文件ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    /**
     * 上传用户ID
     */
    @Column(name = "user_id", nullable = true)
    private Long userId = 1L;

    /**
     * 文件标题
     */
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    /**
     * 文件名
     */
    @Column(name = "filename", nullable = false, length = 255)
    private String filename;

    /**
     * 文件存储路径
     */
    @Column(name = "filepath", length = 500)
    private String filepath;

    /**
     * 封面图片
     */
    @Column(name = "cover_image", length = 500)
    private String coverImage;

    /**
     * 临时字段：base64文件数据
     */
    @Transient
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String base64File;

    /**
     * 文件类型（扩展名）
     */
    @Column(name = "filetype", length = 100)
    private String filetype;

    /**
     * 文件大小（字节）
     */
    @Column(name = "filesize")
    private Long filesize;

    /**
     * 文件描述
     */
    @Column(name = "description", columnDefinition = "text")
    private String description;

    /**
     * 下载次数
     */
    @Column(name = "download_count", columnDefinition = "int default 0")
    private Integer downloadCount = 0;

    /**
     * 查看次数
     */
    @Column(name = "view_count", columnDefinition = "int default 0")
    private Integer viewCount = 0;

    /**
     * 点赞数
     */
    @Column(name = "like_count", columnDefinition = "int default 0")
    private Integer likeCount = 0;

    /**
     * 分类ID
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", referencedColumnName = "id")
    private FileCategory category;

    /**
     * 分类ID（用于JSON序列化）
     */
    @Transient
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer categoryId;

    /**
     * 标签数量
     */
    @Column(name = "tags_count")
    private Integer tagCount = 0;


    /**
     * 是否公开
     */
    @Column(name = "is_public", columnDefinition = "tinyint(1) default 0")
    private Boolean isPublic;

    /**
     * 是否原创
     */
    @Column(name = "is_original", columnDefinition = "tinyint(1) default 0")
    private Boolean isOriginal;

    /**
     * 是否通过：0未审核 1审核通过 2审核拒绝
     */
    @Column(name = "is_passed", columnDefinition = "tinyint default 0")
    private Integer isPassed;

    /**
     * 创建时间
     */
    @Column(name = "created_at", columnDefinition = "timestamp")
    private Timestamp createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", columnDefinition = "timestamp")
    private Timestamp updatedAt;

    /**
     * 发布时间
     */
    @Column(name = "published_at")
    private Timestamp publishedAt;

    /**
     * 标签关联（多对多）
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "file_tags",
            joinColumns = @JoinColumn(name = "file_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id", referencedColumnName = "id")
    )
    private List<Tag> tags;

    /**
     * 点赞关联（一对多）
     */
    @OneToMany(mappedBy = "fileId", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FileLike> fileLikeList;



}