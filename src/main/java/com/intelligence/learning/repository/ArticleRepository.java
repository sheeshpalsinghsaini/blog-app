package com.intelligence.learning.repository;

import com.intelligence.learning.entity.ArticleEntity;
import com.intelligence.learning.entity.CategoryEntity;
import com.intelligence.learning.entity.UserEntity;
import com.intelligence.learning.model.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<ArticleEntity, Long> {

    List<ArticleEntity> findByCategory(CategoryEntity category);
    List<ArticleEntity> findByUser(UserEntity user);
    List<ArticleEntity> findByCategoryAndUser(CategoryEntity category, UserEntity user);
    List<ArticleEntity> findByStatus(Status status);

}
