package com.tyler.blog.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.sql.Timestamp;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "articles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ArticlesPost {

    /**
     * 文章ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Integer id;

    /**
     * 标题
     */
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    /**
     * URL标识
     */
    @Column(name = "slug", nullable = false, length = 200, unique = true)
    private String slug;

    /**
     * 内容
     */
    @Column(name = "content", nullable = false, columnDefinition = "longtext")
    private String content;

    /**
     * 摘要
     */
    @Column(name = "excerpt", length = 300)
    private String excerpt;

    /**
     * 作者ID
     */
    @Column(name = "author_id", nullable = false)
    private Long authorId;

    /**
     * 分类ID
     */
    @Column(name = "category_id")
    private Integer categoryId;

    /**
     * 分类关联
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", referencedColumnName = "id", insertable = false, updatable = false)
    private ArticleCategory articleCategory;

    /**
     * 标签关联（多对多）
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "article_tags",
            joinColumns = @JoinColumn(name = "article_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id", referencedColumnName = "id")
    )
    private List<Tag> tags;

    /**
     * 状态：0草稿 1发布
     */
    @Column(name = "status", columnDefinition = "tinyint(1) default 0")
    private Boolean status;

    /**
     * 浏览量
     */
    @Column(name = "views", columnDefinition = "int unsigned default 0")
    private Integer views;

    /**
     * 点赞数
     */
    @Column(name = "likes", columnDefinition = "int unsigned default 0")
    private Integer likes;

    /**
     * 评论数
     */
    @Column(name = "comments", columnDefinition = "int unsigned default 0")
    private Integer comments;

    /**
     * 是否原创
     */
    @Column(name = "is_original", columnDefinition = "tinyint(1) default 0")
    private Boolean isOriginal;

    /**
     * 是否公开
     */
    @Column(name = "is_public", columnDefinition = "tinyint(1) default 0")
    private Boolean isPublic;

    /**
     * 是否通过：0未审核 1审核通过 2审核拒绝
     */
    @Column(name = "is_passed", columnDefinition = "tinyint default 0")
    private Integer isPassed;

    /**
     * 允许评论
     */
    @Column(name = "allow_comment", columnDefinition = "tinyint(1) default 1")
    private Boolean allowComment;

    /**
     * 封面图
     */
    @Column(name = "cover_image", length = 500)
    private String coverImage;

    /**
     * 标签数量
     */
    @Column(name = "tag_count", columnDefinition = "int unsigned default 0")
    private Integer tagCount;

    /**
     * 创建时间
     */
    @Column(name = "created_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private Timestamp createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private Timestamp updatedAt;

    /**
     * 发布时间
     */
    @Column(name = "published_at")
    private Timestamp publishedAt;

    /**
     * 评论列表（一对多）
     */
    @OneToMany(mappedBy = "articleId", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ArticleComment> articleCommentList;

    /**
     * 点赞列表（一对多）
     */
    @OneToMany(mappedBy = "articleId", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ArticleLike> articleLikeList;


}