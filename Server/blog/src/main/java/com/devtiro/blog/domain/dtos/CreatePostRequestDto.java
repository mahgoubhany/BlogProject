package com.devtiro.blog.domain.dtos;

import com.devtiro.blog.domain.PostStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor @NoArgsConstructor
@Builder
public class CreatePostRequestDto {
    @NotBlank(message = "title is required")
    @Size(min = 3,max=200,message = "title mus be between 3 and 200 char")
    private String title;

    @NotBlank(message = "content is required")
    @Size(min = 10,max=500000,message = "title mus be between {min} and {max} char")
    private String content;

    @NotNull(message = "Category Id is required")
    private UUID categoryId;

    @Builder.Default
    @Size(max =10)
    private Set<UUID> tagIds=new HashSet<>();

    @NotNull(message = "Status is required")
    private PostStatus status;


}
