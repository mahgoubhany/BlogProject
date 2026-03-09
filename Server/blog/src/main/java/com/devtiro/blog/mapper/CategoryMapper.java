package com.devtiro.blog.mapper;

import com.devtiro.blog.domain.PostStatus;
import com.devtiro.blog.domain.dtos.CategoryDto;
import com.devtiro.blog.domain.dtos.CreateCategoryRequest;
import com.devtiro.blog.domain.entities.Category;
import com.devtiro.blog.domain.entities.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel ="spring",unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    @Mapping(target="postCount",source ="posts",qualifiedByName = "calculatedPostCount")
    CategoryDto toDto(Category category);

    Category toEntity(CreateCategoryRequest categoryRequest);

    @Named("calculatedPostCount")
    default long calculatePostCount(List<Post>posts)
    {
        if(posts == null)
        {
            return 0;
        }
       return posts.stream().filter(post-> PostStatus.PUBLISHED.equals(post.getStatus()))
                .count();
    }
}
