package com.tyler.blog.service.impl;

import com.tyler.blog.entity.ArticleLike;
import com.tyler.blog.repository.ArticlesLikeRepository;
import com.tyler.blog.service.ArticlesLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticlesArticlesLikeServiceImpl implements ArticlesLikeService {

    @Autowired
    private ArticlesLikeRepository articlesLikeRepository;

    @Override
    public List<ArticleLike> getAllLikes() {
        return articlesLikeRepository.findAll();
    }

    @Override
    public ArticleLike getLikeById(Integer id) {
        return articlesLikeRepository.findById(id).orElse(null);
    }

    @Override
    public List<ArticleLike> getLikesByArticleId(Integer articleId) {
        return articlesLikeRepository.findByArticleId(articleId);
    }

    @Override
    public List<ArticleLike> getLikesByUserId(Integer userId) {
        return articlesLikeRepository.findByUserId(userId);
    }

    @Override
    public boolean isLiked(Integer articleId, Integer userId) {
        ArticleLike articleLike = articlesLikeRepository.findByArticleIdAndUserId(articleId, userId);
        return articleLike != null;
    }

    @Override
    public ArticleLike createLike(ArticleLike articleLike) {
        return articlesLikeRepository.save(articleLike);
    }

    @Override
    public void deleteLike(Integer id) {
        articlesLikeRepository.deleteById(id);
    }

    @Override
    public void deleteLikeByArticleAndUser(Integer articleId, Integer userId) {
        articlesLikeRepository.deleteByArticleIdAndUserId(articleId, userId);
    }

    @Override
    public Integer countLikesByArticleId(Integer articleId) {
        return articlesLikeRepository.countByArticleId(articleId);
    }

    @Override
    public boolean toggleLike(Integer articleId, Integer userId) {
        ArticleLike existingArticleLike = articlesLikeRepository.findByArticleIdAndUserId(articleId, userId);
        if (existingArticleLike != null) {
            // 已点赞，取消点赞
            articlesLikeRepository.delete(existingArticleLike);
            return false;
        } else {
            // 未点赞，添加点赞
            ArticleLike newArticleLike = new ArticleLike(articleId, userId);
            articlesLikeRepository.save(newArticleLike);
            return true;
        }
    }
}
