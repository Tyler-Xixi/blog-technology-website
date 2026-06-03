package com.tyler.blog.service.impl;
import com.tyler.blog.entity.ArticleComment;
import com.tyler.blog.repository.ArticlesCommentRepository;
import com.tyler.blog.service.ArticlesCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.sql.Timestamp;

@Service
public class ArticlesArticlesCommentServiceImpl implements ArticlesCommentService {

    @Autowired
    private ArticlesCommentRepository articlesCommentRepository;

    @Override
    public List<ArticleComment> getAllComments() {
        return articlesCommentRepository.findAll();
    }

    @Override
    public ArticleComment getCommentById(Integer id) {
        return articlesCommentRepository.findById(id).orElse(null);
    }

    @Override
    public List<ArticleComment> getCommentsByArticleId(Integer articleId) {
        return articlesCommentRepository.findByArticleIdAndStatus(articleId, 1);
    }

    @Override
    public List<ArticleComment> getCommentsByUserId(Integer userId) {
        return articlesCommentRepository.findByUserId(userId);
    }

    @Override
    public List<ArticleComment> getRepliesByParentId(Integer parentId) {
        return articlesCommentRepository.findByParentIdAndStatus(parentId, 1);
    }

    @Override
    public ArticleComment createComment(ArticleComment articleComment) {
        articleComment.setStatus(1); // 默认审核通过
        articleComment.setLikes(0); // 初始点赞数为0
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        articleComment.setCreatedAt(timestamp);
        ArticleComment savedArticleComment = articlesCommentRepository.save(articleComment);
        return savedArticleComment;
    }

    @Override
    public ArticleComment updateComment(ArticleComment articleComment) {
        return articlesCommentRepository.save(articleComment);
    }

    @Override
    public void deleteComment(Integer id) {
        articlesCommentRepository.deleteById(id);
    }

    @Override
    public Integer countCommentsByArticleId(Integer articleId) {
        return articlesCommentRepository.countByArticleId(articleId);
    }

    @Override
    public void incrementCommentLikes(Integer commentId) {
        ArticleComment articleComment = articlesCommentRepository.findById(commentId).orElse(null);
        if (articleComment != null) {
            int currentLikes = articleComment.getLikes() != null ? articleComment.getLikes() : 0;
            articleComment.setLikes(currentLikes + 1);
            articlesCommentRepository.save(articleComment);
        }
    }

    @Override
    public void decrementCommentLikes(Integer commentId) {
        ArticleComment articleComment = articlesCommentRepository.findById(commentId).orElse(null);
        if (articleComment != null) {
            int currentLikes = articleComment.getLikes() != null ? articleComment.getLikes() : 0;
            if (currentLikes > 0) {
                articleComment.setLikes(currentLikes - 1);
                articlesCommentRepository.save(articleComment);
            }
        }
    }

    @Override
    public void approveComment(Integer commentId, Integer status) {
        ArticleComment articleComment = articlesCommentRepository.findById(commentId).orElse(null);
        if (articleComment != null) {
            articleComment.setStatus(status);
            articlesCommentRepository.save(articleComment);
        }
    }
}