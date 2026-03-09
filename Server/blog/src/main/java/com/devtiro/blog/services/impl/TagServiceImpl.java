package com.devtiro.blog.services.impl;

import com.devtiro.blog.domain.entities.Tag;
import com.devtiro.blog.repositories.TagRepository;
import com.devtiro.blog.services.TagService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {
    private final TagRepository tagRepository;
    @Override
    public List<Tag> getTags() {
        return tagRepository.findAllWithPostCount();
    }

    @Transactional
    @Override
    public List<Tag> createTags(Set<String> tagNames) {
        //get existing whole tags records from db from the tag names
         List<Tag>existingTags=tagRepository.findByNameIn(tagNames);
         //extract tag names from the retrieved tags
         Set<String>existingTagNames=existingTags.stream()
                 .map(Tag::getName)
                 .collect(Collectors.toSet());

       //the new non-existing tags in the database
        //get the tageNames that does not exist in the existing tagNames
       List<Tag>newTags=  tagNames.stream().filter(name->!existingTagNames.contains(name))
                 .map(name->Tag.builder()
                         .name(name)
                         .posts(new HashSet<>())
                         .build())
                         .toList();
       List<Tag>savedTags=new ArrayList<>();
       if(!newTags.isEmpty())
       {
           savedTags=tagRepository.saveAll(newTags);
       }
       savedTags.addAll(existingTags);
       return savedTags;
    }
    @Transactional
    @Override
    public void deleteTag(UUID id) {
        //checking if the tag we want to delete is not connected to any post
        //system requires that no tags can be deleted if its associated with posts
        tagRepository.findById(id).ifPresent(tag->{
            if(!tag.getPosts().isEmpty()){
                throw new IllegalStateException("Cannot delete tag with posts ");
            }
            tagRepository.deleteById(id);
        });
    }

    @Override
    public Tag getTagById(UUID id) {
        return tagRepository.findById(id)
                .orElseThrow(()->new EntityNotFoundException("Tag not found with id "+ id));
        }

    @Override
    public List<Tag> getTagByIds(Set<UUID> ids) {
         List<Tag>foundTags=tagRepository.findAllById(ids);
         if(foundTags.size()!= ids.size())
         {throw new EntityNotFoundException("not all specified ids exists");}
         return foundTags;
    }

}
