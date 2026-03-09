package com.devtiro.blog.domain.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor @NoArgsConstructor
@Builder
public class CreateTagsRequest {
    @NotEmpty(message = "at least one name is required")
    @Size(max = 10,message = "maximum is {max} tags allowed")
    private Set<String>names;
}
