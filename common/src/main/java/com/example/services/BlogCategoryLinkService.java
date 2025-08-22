package com.example.services;

import com.example.entities.BlogCategoryLink;
import com.example.repository.BlogCategoryLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogCategoryLinkService {
    private final BlogCategoryLinkRepository blogCategoryLinkRepository;

    public List<BlogCategoryLink> registerBlogInCategories(String blogId, List<String> categoryIds) {
        return categoryIds.stream().map(categoryId -> {
            BlogCategoryLink blogCategoryLink = new BlogCategoryLink(
                    blogId,
                    categoryId
            );

            return blogCategoryLinkRepository.save(blogCategoryLink);
        }).toList();
    }


    public void deleteByBlogId(String blogId){
        blogCategoryLinkRepository.deleteByBlogId(blogId);
    }

    public void deleteByCategoryId(String categoryId){
        blogCategoryLinkRepository.deleteByCategoryId(categoryId);
    }

    public List<BlogCategoryLink> getAllByBlogId(String blogId){
        return blogCategoryLinkRepository.findAllByBlogId(blogId);
    }
}
