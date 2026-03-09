package com.devtiro.blog.mapper;

import com.devtiro.blog.domain.PostStatus;
import com.devtiro.blog.domain.dtos.TagDto;
import com.devtiro.blog.domain.entities.Post;
import com.devtiro.blog.domain.entities.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.Set;

@Mapper(componentModel = "spring",unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface TagMapper {
    @Mapping(target = "postCount", source = "posts", qualifiedByName = "calculatedPostCount")
    TagDto toTagResponse(Tag tag);

    Tag toEntity(TagDto tagDto);

    @Named("calculatedPostCount")
    default int calculatedPostCount(Set<Post> posts) {
        if (posts == null) {
            return 0;
        }

        return (int) posts.stream()
                .filter(post -> post.getStatus() == PostStatus.PUBLISHED)
                .count();
    }
}
