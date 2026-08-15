package com.intelligence.learning.controller;


import com.intelligence.learning.model.dto.ArticleDto;
import com.intelligence.learning.services.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    // create article
    @PostMapping("/articles")
    public ResponseEntity<ArticleDto> createArticle(@RequestBody ArticleDto articleDto) {
        return new ResponseEntity<>(articleService.createArticle(articleDto), HttpStatus.CREATED);
    }

    // fetch all articles
    @GetMapping("/articles")
    public ResponseEntity<List<ArticleDto>> getAll() {
        return new ResponseEntity<>(articleService.getAll(), HttpStatus.OK);
    }

    // get single article
    @GetMapping("/{articleId}")
    public ResponseEntity<ArticleDto> getArticleById(@PathVariable("articleId") Long articleId) {
        return new  ResponseEntity<>(articleService.getArticleById(articleId), HttpStatus.OK);
    }

    // update article
    @PutMapping("/{articleId}")
    public ResponseEntity<ArticleDto> updateArticle(
            @PathVariable("articleId") Long articleId,
            @RequestBody ArticleDto articleDto) {
        return new  ResponseEntity<>(articleService.updateArticle(articleDto, articleId), HttpStatus.OK);
    }

    // delete article
    @PreAuthorize("hasRole('ADMIN')") // Only allow users with the ADMIN role to delete articles
    @DeleteMapping("/{articleId}")
    public ResponseEntity<String> deleteArticle(@PathVariable("articleId") Long articleId) {
        return new ResponseEntity<>(articleService.deleteArticle(articleId), HttpStatus.OK);
    }




}
