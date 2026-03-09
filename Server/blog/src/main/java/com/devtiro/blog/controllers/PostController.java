package com.devtiro.blog.controllers;

import com.devtiro.blog.domain.CreatePostRequest;
import com.devtiro.blog.domain.UpdatePostRequest;
import com.devtiro.blog.domain.dtos.CreatePostRequestDto;
import com.devtiro.blog.domain.dtos.PostDto;
import com.devtiro.blog.domain.dtos.UpdatePostRequestDto;
import com.devtiro.blog.domain.entities.Post;
import com.devtiro.blog.domain.entities.User;
import com.devtiro.blog.mapper.PostMapper;
import com.devtiro.blog.services.PostService;
import com.devtiro.blog.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "api/v1/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;
    private final PostMapper postMapper;
    private final UserService userService;
    @GetMapping
    public ResponseEntity<List<PostDto>>getAllPosts(
            //to filter posts by categories or tags or both (optional)
            @RequestParam(required = false)UUID categoriesId,
            @RequestParam(required = false)UUID tagId){
       List<Post>posts= postService.getAllPosts(categoriesId,tagId);
        List<PostDto>postDtos=posts.stream().map(postMapper::toDto).toList();
        return ResponseEntity.ok(postDtos);

    }

    @GetMapping(path = "/drafts")
    //we use request attribute not request param because it's connected to the authenticated user
    //so its we have to use it in spring security so user does-not send the id in the URL
    //user has to be logged in to access this endpoint
    public ResponseEntity<List<PostDto>>getDrafts(@RequestAttribute UUID userId)
    {
        User loggedInUser=userService.getUserById(userId);
       List<Post>draftPosts= postService.getDraftPosts(loggedInUser);
       List<PostDto>postDtos=draftPosts.stream().map(postMapper::toDto).toList();
       return ResponseEntity.ok(postDtos);
    }

    @PostMapping
    public ResponseEntity<PostDto>createPost(
            @RequestBody CreatePostRequestDto createPostRequestDto,
            @RequestAttribute UUID userId)
    {
        User loggedInuser=userService.getUserById(userId);
        CreatePostRequest createPostRequest=postMapper.toCreatePostRequest(createPostRequestDto);
        Post createPost=postService.createPost(loggedInuser,createPostRequest);
       PostDto createdPostDto= postMapper.toDto(createPost);
       return new ResponseEntity<>(createdPostDto, HttpStatus.CREATED);
    }
    @PutMapping(path = "/{id}")
    public ResponseEntity<PostDto>updatePost(
            @PathVariable UUID id
            , @Valid @RequestBody UpdatePostRequestDto updatePostRequestDto)
    {
        UpdatePostRequest updatePostRequest=postMapper.toUpdatePostRequest(updatePostRequestDto);
       Post updatedPost= postService.updatePost(id,updatePostRequest);
       PostDto updatedPostDto=postMapper.toDto(updatedPost);
       return ResponseEntity.ok(updatedPostDto);
    }
    @GetMapping(path = "/{id}")
    public ResponseEntity<PostDto>getPost(@PathVariable UUID id)
    {
        Post post=postService.getPost(id);
        PostDto postDto=postMapper.toDto(post);
        return ResponseEntity.ok(postDto);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void>deletePost(@PathVariable UUID id)
    {
        postService.deletePost(id);
        return ResponseEntity.noContent().build();
    }

}
