package com.intelligence.learning.mapper;


import com.intelligence.learning.entity.ArticleEntity;
import com.intelligence.learning.model.dto.ArticleDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ArticleMapper {

    // Entity to DTO - handle the paid/isPaid field mismatch
    @Mapping(source = "paid", target = "isPaid")
    ArticleDto toDTO(ArticleEntity articleEntity);

    // DTO to Entity - reverse Mapping
    @Mapping(source = "isPaid", target = "paid")
    ArticleEntity toEntity(ArticleDto articleDto);

    // for updates - merge DTO into existing entity, ignoring null values
    @Mapping(source = "isPaid", target = "paid")
    @Mapping(target = "articleId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "user", ignore = true)
    ArticleEntity updateEntityFromDto(ArticleDto articleDto, @MappingTarget ArticleEntity articleEntity);

}
