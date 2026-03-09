package com.devtiro.blog.services.impl;

import com.devtiro.blog.domain.CreatePostRequest;
import com.devtiro.blog.domain.PostStatus;
import com.devtiro.blog.domain.UpdatePostRequest;
import com.devtiro.blog.domain.entities.Category;
import com.devtiro.blog.domain.entities.Post;
import com.devtiro.blog.domain.entities.Tag;
import com.devtiro.blog.domain.entities.User;
import com.devtiro.blog.repositories.PostRepository;
import com.devtiro.blog.services.CategoryService;
import com.devtiro.blog.services.PostService;
import com.devtiro.blog.services.TagService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final CategoryService categoryService;
    private final TagService tagService;

    private static  final int WordPerMin=200;

    @Override
    public Post getPost(UUID id) {
        return postRepository.findById(id)
                .orElseThrow(()->new EntityNotFoundException("post donesot exists with id "+id));
    }

    @Override
    public List<Post> getAllPosts(UUID categoriyId, UUID tagId) {
        //since in the post controller the categoryId and the TagId is both optional
        //so let's check if the user enters them both
        //we have to retrieve the all published posts that match the categoryId,tagId
        if(categoriyId!=null && tagId!=null)
        {
          Category category= categoryService.getCategoryById(categoriyId);
          Tag tag=tagService.getTagById(tagId);
         return postRepository.findAllByStatusAndCategoryAndTagsContaining(
                  PostStatus.PUBLISHED,
                  category,
                  tag
          );

        }
        //if user wants to filter posts with categoryId only
        if(categoriyId!=null)
        {
            Category category=categoryService.getCategoryById(categoriyId);
            return postRepository.findAllByStatusAndCategory(
                    PostStatus.PUBLISHED,
                    category
            );
        }
        //if user wants to filter posts with tagId only
        if(tagId!=null)
        {
            Tag tag=tagService.getTagById(tagId);
            return postRepository.findAllByStatusAndTagsContaining(
                    PostStatus.PUBLISHED,
                    tag
            );
        }
        //if user does-not enter category or tag and want all posts
        return postRepository.findAllByStatus(PostStatus.PUBLISHED);
    }

    //to get the draft posts (posts with enum=drafts)
    @Override
    public List<Post> getDraftPosts(User user) {
        return postRepository.findAllByAuthorAndStatus(user,PostStatus.DRAFT);

    }

    @Transactional
    @Override
    public Post createPost(User user,CreatePostRequest createPostRequest) {
        Post newPost=new Post();
        newPost.setTitle(createPostRequest.getTitle());
        newPost.setContent(createPostRequest.getContent());
        newPost.setStatus(createPostRequest.getStatus());
        newPost.setAuthor(user);
        newPost.setReadingTime(calculateReadingTime(createPostRequest.getContent()));

       Category category= categoryService.getCategoryById(createPostRequest.getCategoryId());
       newPost.setCategory(category);
       Set<UUID>tagIds=createPostRequest.getTagIds();
       List<Tag>tags=tagService.getTagByIds(tagIds);
       newPost.setTags(new HashSet<>(tags));
       return postRepository.save(newPost);
    }
    @Transactional
    @Override
    public Post updatePost(UUID id, UpdatePostRequest updatePostRequest) {
        Post exisistingPost= postRepository.findById(id).
                orElseThrow(()->new EntityNotFoundException("post not found with id "+id));
        exisistingPost.setTitle(updatePostRequest.getTitle());
        exisistingPost.setStatus(updatePostRequest.getStatus());
        exisistingPost.setContent(updatePostRequest.getContent());
        String content=exisistingPost.getContent();
        exisistingPost.setReadingTime(calculateReadingTime(content));
       UUID updatePostRequestCategoryId=updatePostRequest.getCategoryId();
       if(!exisistingPost.getCategory().getId().equals(updatePostRequestCategoryId))
       {
          Category newCategory= categoryService.getCategoryById(updatePostRequestCategoryId);
           exisistingPost.setCategory(newCategory);
       }
       Set<UUID>existingTagIds=exisistingPost.getTags().stream().map(Tag::getId).collect(Collectors.toSet());
       Set<UUID>updatePostRequestTagIds=updatePostRequest.getTagIds();
       if(!existingTagIds.equals(updatePostRequest.getTagIds()))
       {
          List<Tag> newTags=tagService.getTagByIds(updatePostRequestTagIds);
          exisistingPost.setTags(new HashSet<>(newTags));
       }
       return postRepository.save(exisistingPost);

    }

    @Override
    public void deletePost(UUID id) {
        Post exisistingpost=postRepository.findById(id)
                .orElseThrow(()->new EntityNotFoundException("no post bu id "+id));
        postRepository.delete(exisistingpost);
    }

    private Integer calculateReadingTime(String content)
    {
        if(content==null || content.isEmpty())
            return 0;
        int wordCount= content.trim().split("\\s").length;
        return (int) Math.ceil((double)wordCount/WordPerMin);
    }

}
