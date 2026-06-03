package com.tyler.blog.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.List;

/**
 * 文章数据传输对象，用于接收前端请求
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticlesPostDTO {

    private String title;
    private String content;
    private String excerpt;
    private String slug;
    private Long authorId;
    private Integer categoryId;
    private String coverImage;
    private Boolean isOriginal;
    private Boolean isPublic;
    private Boolean status;
    private Boolean allowComment;
    private List<TagDTO> tags;

    /**
     * 标签DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TagDTO {
        private String name;
    }

    /**
     * 转换为ArticlesPost实体
     * @return ArticlesPost实体
     */
    public ArticlesPost toEntity() {
        ArticlesPost article = ArticlesPost.builder()
                .title(title)
                .content(content)
                .excerpt(excerpt)
                .slug(slug)
                .authorId(authorId)
                .categoryId(categoryId)
                .coverImage(coverImage)
                .isOriginal(isOriginal != null ? isOriginal : false)
                .isPublic(isPublic != null ? isPublic : false)
                .status(status != null ? status : false)
                .allowComment(allowComment != null ? allowComment : true)
                .build();
        
        // 注意：这里不设置tags，避免Hibernate的TransientObjectException
        // 标签关联需要通过单独的逻辑处理
        
        return article;
    }
}
