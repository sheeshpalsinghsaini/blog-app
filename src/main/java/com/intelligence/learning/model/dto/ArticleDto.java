package com.intelligence.learning.model.dto;

import com.intelligence.learning.model.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Component
public class ArticleDto {

    private Long articleId;
    private String title;
    private String shortDescription;
    private String content;
    private Boolean isPaid;
    private Status status;
    private LocalDateTime publishedDate;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private Double rating;
    private Double price;
    private Double readingMinutes;


}
