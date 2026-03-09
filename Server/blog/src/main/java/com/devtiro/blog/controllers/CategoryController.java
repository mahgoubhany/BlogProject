package com.devtiro.blog.controllers;

import com.devtiro.blog.domain.dtos.CategoryDto;
import com.devtiro.blog.domain.dtos.CreateCategoryRequest;
import com.devtiro.blog.domain.entities.Category;
import com.devtiro.blog.mapper.CategoryMapper;
import com.devtiro.blog.repositories.CategoryRepository;
import com.devtiro.blog.services.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path="/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @GetMapping()
    public ResponseEntity<List<CategoryDto>>listCategories()
    {
        List<CategoryDto>categories=categoryService.listCategories()
                .stream().map(categoryMapper::toDto)
                .toList();
        return ResponseEntity.ok(categories);
    }

    @PostMapping()
    //@Valid to check the CreateCategoryRequestDTO validation
    public ResponseEntity<CategoryDto>createCategory(
            @Valid @RequestBody CreateCategoryRequest categoryRequest)
    {
        Category CategoryToCreate=categoryMapper.toEntity(categoryRequest);
       Category SavedCategory= categoryService.createCategory(CategoryToCreate);
       return new ResponseEntity<>(
               categoryMapper.toDto(SavedCategory),
               HttpStatus.CREATED
       );
    }
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Void>deleteCategory(@PathVariable UUID id)
    {
        categoryService.deleteCategory(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
