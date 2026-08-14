package com.intelligence.learning.services.impl;

import com.intelligence.learning.model.dto.ArticleDto;
import com.intelligence.learning.services.ArticleService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;


@Service
public class ArticleServiceImpl implements ArticleService {

    List<ArticleDto> articles = new ArrayList<>();
    Random random = new Random();


//    private Long id;
//    private String title;
//    private String shortDescription;
//    private String content;
//    private Boolean isPaid;
//    private Double price;
//    private Integer readingMinutes;


    public ArticleServiceImpl(){

        ArticleDto article01 = ArticleDto.builder()
                .articleId(getRandomNumber())
                .title("Title One")
                .shortDescription("Short Description")
                .content("Content One")
                .isPaid(true)
                .price(10.0)
                .readingMinutes(10.2)
                .build();
        ArticleDto article02 = ArticleDto.builder()
                .articleId(getRandomNumber())
                .title("Title Two")
                .shortDescription("Short Description")
                .content("Content Two")
                .isPaid(true)
                .price(13.0)
                .readingMinutes(12.2)
                .build();

        articles.add(article01);
        articles.add(article02);


    }


    public Long getRandomNumber(){
        return random.nextLong(10,100);
    }



    @Override
    public List<ArticleDto> getAll() {
        return articles;
    }

    @Override
    public ArticleDto getArticleById(Long articleId) {

        if (articleId == null) {
            throw new RuntimeException("Article Id cannot be null");
        }

        return articles
                .stream()
                .filter(article -> Objects.equals(article.getArticleId(), articleId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Article not found with article Id : {}"+articleId));
    }

    @Override
    public ArticleDto createArticle(ArticleDto articleDto) {
        ArticleDto article01 = ArticleDto.builder()
                .articleId(getRandomNumber())
                .title(articleDto.getTitle())
                .shortDescription(articleDto.getShortDescription())
                .content(articleDto.getContent())
                .isPaid(articleDto.getIsPaid())
                .price(articleDto.getPrice())
                .readingMinutes(articleDto.getReadingMinutes())
                .build();

        articles.add(article01);
        return article01;
    }

    @Override
    public ArticleDto updateArticle(ArticleDto articleDto, Long articleId) {

      return   articles.stream()
                .filter(article -> Objects.equals(article.getArticleId(), articleDto.getArticleId()))
                .map(article -> ArticleDto.builder()
                                .title(articleDto.getTitle())
                                .shortDescription(articleDto.getShortDescription())
                                .content(articleDto.getContent())
                                .isPaid(articleDto.getIsPaid())
                                .price(articleDto.getPrice())
                                .readingMinutes(articleDto.getReadingMinutes())
                                .build()
                )
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Article not found with article Id : {}"+articleId));
    }

    @Override
    public String deleteArticle(Long articleId) {

         articles.stream()
                .filter(article -> Objects.equals(article.getArticleId(), articleId))
                .findFirst()
                .ifPresentOrElse(articles::remove,()->{
                    throw new RuntimeException("Article not found with article Id : %d".formatted(articleId));
                });

                return "Article Deleted Successfully With ID: %d".formatted(articleId);
    }
}
