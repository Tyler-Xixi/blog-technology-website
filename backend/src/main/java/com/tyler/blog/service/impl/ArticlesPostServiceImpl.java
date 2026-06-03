package com.tyler.blog.service.impl;

import com.tyler.blog.entity.ArticleLike;
import com.tyler.blog.entity.ArticlesPost;
import com.tyler.blog.entity.ArticlesPostDTO;
import com.tyler.blog.entity.Tag;
import com.tyler.blog.repository.ArticlesPostRepository;
import com.tyler.blog.repository.ArticleTagRepository;
import com.tyler.blog.repository.ArticlesLikeRepository;
import com.tyler.blog.repository.TagRepository;
import com.tyler.blog.service.ArticlesPostService;
import com.tyler.blog.service.ArticleLogService;
import com.tyler.blog.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Service
public class ArticlesPostServiceImpl implements ArticlesPostService {

    @Autowired
    private ArticlesPostRepository articlesPostRepository;
    
    @Autowired
    private ArticleTagRepository articleTagRepository;
    
    @Autowired
    private ArticlesLikeRepository articlesLikeRepository;
    
    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private ArticleLogService articleLogService;

    @Autowired
    private MessageService messageService;

    /**
     * 获取所有文章
     * @return 文章列表
     */
    @Override
    public List<ArticlesPost> getAllArticles() {
        return articlesPostRepository.findAll();
    }

    @Override
    public List<ArticlesPost> getPublicArticles() {
        return articlesPostRepository.findByIsPublicTrue();
    }

    @Override
    public List<ArticlesPost> getPublicPassedArticles() {
        return articlesPostRepository.findByIsPublicTrueAndIsPassedTrue();
    }

    @Override
    public List<ArticlesPost> getPublicPassedArticlesByCategoryId(Integer categoryId) {
        return articlesPostRepository.findByIsPublicTrueAndIsPassedTrueAndCategoryId(categoryId);
    }

    /**
     * 分页获取文章
     * @param pageable 分页参数
     * @return 分页文章列表
     */
    @Override
    public Page<ArticlesPost> getArticlesByPage(Pageable pageable) {
        return articlesPostRepository.findAll(pageable);
    }

    /**
     * 根据ID获取文章
     * @param id 文章ID
     * @return 文章对象，如果不存在则返回null
     */
    @Override
    public ArticlesPost getArticleById(Integer id) {
        return articlesPostRepository.findById(id).orElse(null);
    }

    /**
     * 根据slug获取文章
     * @param slug 文章别名
     * @return 文章对象
     */
    @Override
    public ArticlesPost getArticleBySlug(String slug) {
        return articlesPostRepository.findBySlug(slug);
    }

    /**
     * 创建文章
     * @param article 文章对象
     * @return 创建的文章对象
     */
    @Override
    @Transactional
    public ArticlesPost createArticle(ArticlesPost article) {
        return createArticle(article, null);
    }
    
    /**
     * 创建文章（带标签）
     * @param article 文章对象
     * @param tags 标签列表
     * @return 创建的文章对象
     * @throws IllegalArgumentException 如果标签数量超过10个
     */
    @Override
    @Transactional
    public ArticlesPost createArticle(ArticlesPost article, List<ArticlesPostDTO.TagDTO> tags) {        
        // 检查标签数量
        if (tags != null && tags.size() > 10) {
            throw new IllegalArgumentException("标签数量不能超过10个");
        }
        
        // 设置创建时间为当前时间
        article.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        
        // 设置发布时间：如果 isPublic 为 true，则设置 publishedAt 为当前时间
        if (Boolean.TRUE.equals(article.getIsPublic())) {
            article.setPublishedAt(new Timestamp(System.currentTimeMillis()));
        }
        
        // 设置slug
        if (article.getSlug() == null || article.getSlug().isEmpty()) {
            article.setSlug(generateSlug(article.getTitle()));
        }
        // 设置默认值
        if (article.getViews() == null) {
            article.setViews(0);
        }
        if (article.getLikes() == null) {
            article.setLikes(0);
        }
        if (article.getComments() == null) {
            article.setComments(0);
        }
        if (article.getTagCount() == null) {
            article.setTagCount(0);
        }
        if (article.getIsOriginal() == null) {
            article.setIsOriginal(false);
        }
        if (article.getIsPublic() == null) {
            article.setIsPublic(false);
        }
        if (article.getIsPassed() == null) {
            article.setIsPassed(0);
        }
        if (article.getAllowComment() == null) {
            article.setAllowComment(true);
        }
        if (article.getStatus() == null) {
            article.setStatus(false);
        }
        
        System.out.println("准备保存文章到数据库");
        ArticlesPost savedArticle = articlesPostRepository.save(article);
        System.out.println("文章保存成功，ID: " + savedArticle.getId());
        
        if (Boolean.TRUE.equals(savedArticle.getIsPublic())) {
            articleLogService.logArticleAction(
                savedArticle.getId(),
                savedArticle.getTitle(),
                savedArticle.getAuthorId() != null ? savedArticle.getAuthorId().longValue() : null,
                null,
                "CREATE",
                "创建了新文章"
            );
        }
        
        // 处理标签关联
        if (tags != null && !tags.isEmpty()) {
            System.out.println("开始处理标签，数量: " + tags.size());
            List<Tag> articleTags = new ArrayList<>();
            
            for (ArticlesPostDTO.TagDTO tagDTO : tags) {
                if (tagDTO != null && tagDTO.getName() != null && !tagDTO.getName().isEmpty()) {
                    // 查找或创建标签
                    Tag existingTag = tagRepository.findByName(tagDTO.getName());
                    if (existingTag == null) {
                        // 创建新标签
                        existingTag = new Tag();
                        existingTag.setName(tagDTO.getName());
                        existingTag.setSlug(generateSlug(tagDTO.getName()));
                        existingTag.setCount(0);
                        existingTag.setCreatedAt(new Timestamp(System.currentTimeMillis()));
                        existingTag.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
                        existingTag = tagRepository.save(existingTag);
                        System.out.println("创建新标签: " + existingTag.getName() + "，slug: " + existingTag.getSlug());
                    }
                    
                    // 添加到文章标签列表
                    articleTags.add(existingTag);
                    
                    // 更新标签计数
                    int currentCount = existingTag.getCount() != null ? existingTag.getCount() : 0;
                    existingTag.setCount(currentCount + 1);
                    existingTag.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
                    tagRepository.save(existingTag);
                }
            }
            
            // 设置文章标签并更新标签计数
            if (!articleTags.isEmpty()) {
                savedArticle.setTags(articleTags);
                savedArticle.setTagCount(articleTags.size());
                savedArticle = articlesPostRepository.save(savedArticle);
                System.out.println("标签关联成功，数量: " + articleTags.size());
            }
        }
        
        return savedArticle;
    }
    
    /**
     * 从标题生成slug
     * @param title 文章标题
     * @return 生成的slug
     */
    private String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("\\s+", "-")
                .replaceAll("[^a-z0-9-]", "")
                .replaceAll("-+", "-")
                .replaceAll("^-|$-", "")
                .concat("-" + System.currentTimeMillis());
    }

    /**
     * 更新文章
     * @param id 文章ID
     * @param article 文章对象
     * @return 更新后的文章对象，如果文章不存在则返回null
     * @throws IllegalArgumentException 如果标签数量超过10个
     */
    @Override
    public ArticlesPost updateArticle(Integer id, ArticlesPost article) {
        ArticlesPost existingArticle = articlesPostRepository.findById(id).orElse(null);
        if (existingArticle != null) {
            // 检查标签数量是否超过10个
            if (article.getTags() != null && article.getTags().size() > 10) {
                throw new IllegalArgumentException("标签数量不能超过10个");
            }
            existingArticle.setTitle(article.getTitle());
            existingArticle.setSlug(article.getSlug());
            existingArticle.setContent(article.getContent());
            existingArticle.setExcerpt(article.getExcerpt());
            existingArticle.setAuthorId(article.getAuthorId());
            existingArticle.setCategoryId(article.getCategoryId());
            existingArticle.setStatus(article.getStatus());
            existingArticle.setIsOriginal(article.getIsOriginal());
            existingArticle.setAllowComment(article.getAllowComment());
            existingArticle.setCoverImage(article.getCoverImage());
            // 设置标签数量
            if (article.getTags() != null) {
                existingArticle.setTagCount(article.getTags().size());
            }
            existingArticle.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            if (article.getStatus() != null && article.getStatus() && existingArticle.getPublishedAt() == null) {
                existingArticle.setPublishedAt(new Timestamp(System.currentTimeMillis()));
            }
            ArticlesPost updatedArticle = articlesPostRepository.save(existingArticle);
            
            if (Boolean.TRUE.equals(updatedArticle.getIsPublic())) {
                articleLogService.logArticleAction(
                    updatedArticle.getId(),
                    updatedArticle.getTitle(),
                    updatedArticle.getAuthorId() != null ? updatedArticle.getAuthorId().longValue() : null,
                    null,
                    "UPDATE",
                    "更新了文章内容"
                );
            }
            
            return updatedArticle;
        }
        return null;
    }

    /**
     * 删除文章
     * @param id 文章ID
     */
    @Override
    @Transactional
    public void deleteArticle(Integer id) {
        ArticlesPost article = articlesPostRepository.findById(id).orElse(null);
        if (article != null) {
            if (Boolean.TRUE.equals(article.getIsPublic())) {
                articleLogService.logArticleAction(
                    article.getId(),
                    article.getTitle(),
                    article.getAuthorId() != null ? article.getAuthorId().longValue() : null,
                    null,
                    "DELETE",
                    "删除了文章"
                );
            }
            
            if (article.getTags() != null) {
                article.getTags().clear();
                articlesPostRepository.save(article);
            }
            articlesPostRepository.deleteById(id);
        }
    }

    /**
     * 根据作者ID获取文章列表
     * @param authorId 作者ID
     * @return 文章列表
     */
    @Override
    public List<ArticlesPost> getArticlesByAuthorId(Integer authorId) {
        return articlesPostRepository.findByAuthorId(authorId);
    }

    /**
     * 根据分类ID获取文章列表
     * @param categoryId 分类ID
     * @return 文章列表
     */
    @Override
    public List<ArticlesPost> getArticlesByCategoryId(Integer categoryId) {
        return articlesPostRepository.findByCategoryId(categoryId);
    }

    /**
     * 根据状态获取文章列表
     * @param status 状态
     * @return 文章列表
     */
    @Override
    public List<ArticlesPost> getArticlesByStatus(Boolean status) {
        return articlesPostRepository.findByStatus(status);
    }

    /**
     * 获取已发布文章，按发布时间降序排列
     * @return 文章列表
     */
    @Override
    public List<ArticlesPost> getPublishedArticlesOrderByPublishedAtDesc() {
        return articlesPostRepository.findPublishedArticlesOrderByPublishedAtDesc();
    }

    /**
     * 获取已发布文章，按浏览量降序排列
     * @return 文章列表
     */
    @Override
    public List<ArticlesPost> getPublishedArticlesOrderByViewsDesc() {
        return articlesPostRepository.findPublishedArticlesOrderByViewsDesc();
    }

    /**
     * 获取已发布文章，按点赞数降序排列
     * @return 文章列表
     */
    @Override
    public List<ArticlesPost> getPublishedArticlesOrderByLikesDesc() {
        return articlesPostRepository.findPublishedArticlesOrderByLikesDesc();
    }

    /**
     * 获取已发布文章，按评论数降序排列
     * @return 文章列表
     */
    @Override
    public List<ArticlesPost> getPublishedArticlesOrderByCommentsDesc() {
        return articlesPostRepository.findPublishedArticlesOrderByCommentsDesc();
    }

    /**
     * 根据标签ID获取文章列表
     * @param tagId 标签ID
     * @return 文章列表
     */
    @Override
    public List<ArticlesPost> getArticlesByTagId(Integer tagId) {
        return articlesPostRepository.findArticlesByTagId(tagId);
    }

    /**
     * 统计已发布文章数量
     * @return 文章数量
     */
    @Override
    public Integer countPublishedArticles() {
        return articlesPostRepository.countPublishedArticles();
    }

    /**
     * 统计指定作者的已发布文章数量
     * @param authorId 作者ID
     * @return 文章数量
     */
    @Override
    public Integer countPublishedArticlesByAuthorId(Integer authorId) {
        return articlesPostRepository.countPublishedArticlesByAuthorId(authorId);
    }

    /**
     * 统计指定分类的已发布文章数量
     * @param categoryId 分类ID
     * @return 文章数量
     */
    @Override
    public Integer countPublishedArticlesByCategoryId(Integer categoryId) {
        return articlesPostRepository.countPublishedArticlesByCategoryId(categoryId);
    }

    /**
     * 统计指定标签的已发布文章数量
     * @param tagId 标签ID
     * @return 文章数量
     */
    @Override
    public Integer countPublishedArticlesByTagId(Integer tagId) {
        return articlesPostRepository.countPublishedArticlesByTagId(tagId);
    }

    /**
     * 增加文章浏览量
     * @param articleId 文章ID
     * @return 增加后的浏览量
     */
    @Override
    public Integer incrementArticleViews(Integer articleId) {
        ArticlesPost article = articlesPostRepository.findById(articleId).orElse(null);
        if (article != null) {
            Integer views = article.getViews() == null ? 0 : article.getViews();
            article.setViews(views + 1);
            articlesPostRepository.save(article);
            return article.getViews();
        }
        return 0;
    }

    /**
     * 增加文章点赞数
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 增加后的点赞数
     */
    @Override
    @Transactional
    public Integer incrementArticleLikes(Integer articleId, Integer userId) {
        // 检查文章是否存在
        ArticlesPost article = articlesPostRepository.findById(articleId).orElse(null);
        if (article == null) {
            return 0;
        }
        
        // 检查用户是否已经点赞
        ArticleLike existingArticleLike = articlesLikeRepository.findByArticleIdAndUserId(articleId, userId);
        if (existingArticleLike != null) {
            // 用户已经点赞，直接返回当前点赞数
            return article.getLikes() == null ? 0 : article.getLikes();
        }
        
        // 用户未点赞，添加点赞记录并增加点赞数
        ArticleLike newArticleLike = new ArticleLike(articleId, userId);
        articlesLikeRepository.save(newArticleLike);
        
        Integer likes = article.getLikes() == null ? 0 : article.getLikes();
        article.setLikes(likes + 1);
        articlesPostRepository.save(article);
        
        if (Boolean.TRUE.equals(article.getIsPublic())) {
            articleLogService.logArticleAction(
                articleId,
                article.getTitle(),
                userId != null ? userId.longValue() : null,
                null,
                "LIKE",
                "点赞了文章"
            );
        }
        
        return article.getLikes();
    }

    /**
     * 减少文章点赞数
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 减少后的点赞数
     */
    @Override
    @Transactional
    public Integer decrementArticleLikes(Integer articleId, Integer userId) {
        // 检查文章是否存在
        ArticlesPost article = articlesPostRepository.findById(articleId).orElse(null);
        if (article == null) {
            return 0;
        }
        
        // 检查用户是否已经点赞
        ArticleLike existingArticleLike = articlesLikeRepository.findByArticleIdAndUserId(articleId, userId);
        if (existingArticleLike == null) {
            // 用户未点赞，直接返回当前点赞数
            return article.getLikes() == null ? 0 : article.getLikes();
        }
        
        // 用户已点赞，删除点赞记录并减少点赞数
        articlesLikeRepository.delete(existingArticleLike);
        
        Integer likes = article.getLikes() == null ? 0 : article.getLikes();
        if (likes > 0) {
            article.setLikes(likes - 1);
            articlesPostRepository.save(article);
        }
        
        return article.getLikes();
    }

    /**
     * 检查用户是否已点赞文章
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    @Override
    public boolean hasUserLikedArticle(Integer articleId, Integer userId) {
        ArticleLike existingArticleLike = articlesLikeRepository.findByArticleIdAndUserId(articleId, userId);
        return existingArticleLike != null;
    }

    /**
     * 增加文章评论数
     * @param articleId 文章ID
     * @return 增加后的评论数
     */
    @Override
    public Integer incrementArticleComments(Integer articleId) {
        ArticlesPost article = articlesPostRepository.findById(articleId).orElse(null);
        if (article != null) {
            Integer comments = article.getComments() == null ? 0 : article.getComments();
            article.setComments(comments + 1);
            articlesPostRepository.save(article);
            return article.getComments();
        }
        return 0;
    }

    /**
     * 减少文章评论数
     * @param articleId 文章ID
     * @return 减少后的评论数
     */
    @Override
    public Integer decrementArticleComments(Integer articleId) {
        ArticlesPost article = articlesPostRepository.findById(articleId).orElse(null);
        if (article != null) {
            Integer comments = article.getComments() == null ? 0 : article.getComments();
            if (comments > 0) {
                article.setComments(comments - 1);
                articlesPostRepository.save(article);
            }
            return article.getComments();
        }
        return 0;
    }

    /**
     * 发布文章
     * @param id 文章ID
     * @return 发布后的文章对象，如果文章不存在则返回null
     */
    @Override
    public ArticlesPost publishArticle(Integer id) {
        ArticlesPost article = articlesPostRepository.findById(id).orElse(null);
        if (article != null) {
            article.setStatus(true);
            if (article.getPublishedAt() == null) {
                article.setPublishedAt(new Timestamp(System.currentTimeMillis()));
            }
            return articlesPostRepository.save(article);
        }
        return null;
    }

    /**
     * 保存草稿文章
     * @param article 文章对象
     * @return 保存的文章对象
     * @throws IllegalArgumentException 如果标签数量超过10个
     */
    @Override
    public ArticlesPost saveDraftArticle(ArticlesPost article) {
        // 检查标签数量是否超过10个
        if (article.getTags() != null && article.getTags().size() > 10) {
            throw new IllegalArgumentException("标签数量不能超过10个");
        }
        // 设置标签数量
        if (article.getTags() != null) {
            article.setTagCount(article.getTags().size());
        }
        article.setStatus(false);
        return articlesPostRepository.save(article);
    }

    /**
     * 搜索文章
     * @param keyword 搜索关键词
     * @param pageable 分页参数
     * @return 分页文章列表
     */
    @Override
    public Page<ArticlesPost> searchArticles(String keyword, Pageable pageable) {
        Specification<ArticlesPost> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isEmpty()) {
                predicates.add(cb.like(root.get("title"), "%" + keyword + "%"));
                predicates.add(cb.like(root.get("content"), "%" + keyword + "%"));
                predicates.add(cb.like(root.get("excerpt"), "%" + keyword + "%"));
            }
            predicates.add(cb.equal(root.get("status"), true));
            return cb.or(predicates.toArray(new Predicate[0]));
        };
        return articlesPostRepository.findAll(spec, pageable);
    }

    /**
     * 批量删除文章
     * @param ids 文章ID列表
     */
    @Override
    @Transactional
    public void batchDeleteArticles(List<Integer> ids) {
        for (Integer id : ids) {
            ArticlesPost article = articlesPostRepository.findById(id).orElse(null);
            if (article != null && article.getTags() != null) {
                article.getTags().clear();
                articlesPostRepository.save(article);
            }
        }
        articlesPostRepository.deleteAllById(ids);
    }

    @Override
    @Transactional
    public ArticlesPost setArticlePublic(Integer id) {
        ArticlesPost article = articlesPostRepository.findById(id).orElse(null);
        if (article == null) {
            throw new IllegalArgumentException("文章不存在");
        }
        article.setIsPublic(true);
        article.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        
        // 设置发布时间为当前时间
        if (article.getPublishedAt() == null) {
            article.setPublishedAt(new Timestamp(System.currentTimeMillis()));
        }
        
        ArticlesPost savedArticle = articlesPostRepository.save(article);
        
        articleLogService.logArticleAction(
            savedArticle.getId(),
            savedArticle.getTitle(),
            savedArticle.getAuthorId() != null ? savedArticle.getAuthorId().longValue() : null,
            null,
            "PUBLIC",
            "公开了文章"
        );
        
        return savedArticle;
    }

    @Override
    @Transactional
    public ArticlesPost setArticlePassed(Integer id) {
        ArticlesPost article = articlesPostRepository.findById(id).orElse(null);
        if (article == null) {
            throw new IllegalArgumentException("文章不存在");
        }
        article.setIsPassed(1);
        article.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        ArticlesPost savedArticle = articlesPostRepository.save(article);    
        
        // 发送审核通过消息给作者
        if (article.getAuthorId() != null) {
            String content = "您的文章《" + article.getTitle() + "》已通过审核"; 
            messageService.sendMessage(article.getAuthorId(), id, "ARTICLE", content);
        }
        
        return savedArticle;
    }

    @Override
    @Transactional
    public ArticlesPost rejectArticle(Integer id, String reason) {
        ArticlesPost article = articlesPostRepository.findById(id).orElse(null);
        if (article == null) {
            throw new IllegalArgumentException("文章不存在");
        }
        
        // 设置文章为拒绝状态
        article.setIsPassed(2);
        article.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        ArticlesPost savedArticle = articlesPostRepository.save(article);
        
        // 发送拒绝消息给作者
        if (article.getAuthorId() != null) {
            String content = "您的文章《" + article.getTitle() + "》被拒绝，原因：" + reason;
            messageService.sendMessage(article.getAuthorId(), id, "ARTICLE", content);
        }
            
        return savedArticle;
    }
}