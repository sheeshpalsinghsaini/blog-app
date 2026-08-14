package com.intelligence.learning.services;

import com.intelligence.learning.model.dto.ArticleDto;

import java.util.List;

public interface ArticleService {

    List<ArticleDto> getAll();
    ArticleDto getArticleById(Long articleId);
    ArticleDto createArticle(ArticleDto articleDto);
    ArticleDto updateArticle(ArticleDto articleDto, Long articleId);
    String deleteArticle(Long articleId);

}
