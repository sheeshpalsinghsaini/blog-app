package com.intelligence.learning.services.impl;

import com.intelligence.learning.exception.ResourceNotFoundException;
import com.intelligence.learning.mapper.ArticleMapper;
import com.intelligence.learning.model.dto.ArticleDto;
import com.intelligence.learning.repository.ArticleRepository;
import com.intelligence.learning.services.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@Primary
@RequiredArgsConstructor
public class ArticleServiceDBImpl implements ArticleService {

    private  final ArticleRepository articleRepository;
    private final ArticleMapper articleMapper;



    @Override
    public List<ArticleDto> getAll() {
        return articleRepository.findAll()
                .stream()
                .map(articleMapper::toDTO)
                .toList();
    }

    @Override
    public ArticleDto getArticleById(Long articleId) {
        return Optional.ofNullable(articleId)
                .flatMap(articleRepository::findById)
                .map(articleMapper::toDTO)
                .orElseThrow(()-> new ResourceNotFoundException("Resource Not Found"));
    }

    @Override
    public ArticleDto createArticle(ArticleDto articleDto) {
        return Optional.ofNullable(articleDto)
                .map(articleMapper::toEntity)
                .map(articleRepository::save)
                .map(articleMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Failed to create article"));
    }

    @Override
    public ArticleDto updateArticle(ArticleDto articleDto, Long articleId) {
        return Optional.ofNullable(articleId)
                .flatMap(articleRepository::findById)
                .map(articleEntity -> articleMapper.updateEntityFromDto(articleDto, articleEntity))
                .map(articleRepository::save)
                .map(articleMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Resource Not Found"));
    }

    @Override
    public String deleteArticle(Long articleId) {
        return Optional.ofNullable(articleId)
                .flatMap(articleRepository::findById)
                .map(articleEntity -> {
                    articleRepository.delete(articleEntity);
                    return "Article has been deleted Successfully, Deleted id: %s ".formatted(articleId.toString());
                })
                .orElseThrow(() -> new ResourceNotFoundException("Resource Not Found"));
    }
}
