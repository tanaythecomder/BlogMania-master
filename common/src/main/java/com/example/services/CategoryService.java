package com.example.services;

import com.example.dto.req.CategoryIdListRequest;
import com.example.dto.req.CreateCategoryRequest;
import com.example.dto.req.UpdateCategoryRequest;
import com.example.dto.res.BlogCardDetails;
import com.example.dto.res.CategoryElaborateDetails;
import com.example.dto.res.CategoryEntry;
import com.example.dto.res.CreateCategoryResponse;
import com.example.entities.Admin;
import com.example.entities.Blog;
import com.example.entities.Category;
import com.example.repository.AdminRepository;
import com.example.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final AdminRepository adminRepository;
    private final BlogCategoryLinkService blogCategoryLinkService;

    public CreateCategoryResponse createCategory(CreateCategoryRequest createCategoryRequest, String createdById) {
        Category category = new Category(
                createCategoryRequest.getCategoryName(),
                createCategoryRequest.getDescription(),
                createdById
                );

        String id = categoryRepository.save(category).getId();
        Admin admin = adminRepository.findById(createdById).orElse(null);
        String name = "---";
        if(admin != null){
            name = admin.getName();
        }

        return CreateCategoryResponse.builder()
                .id(id.toString())
                .name(createCategoryRequest.getCategoryName())
                .description(createCategoryRequest.getDescription())
                .createdByName(name)
                .createdOn(new Date())
                .build();
    }

    public List<CategoryElaborateDetails> getAllCategoriesElaborateDetails() {
        List<Category>categories = categoryRepository.findAll();
        List<CategoryElaborateDetails> categoryElaborateDetails = new ArrayList<>();

        for(Category c : categories){
            Admin admin = adminRepository.findById(c.getCreatedById()).orElse(null);
            String name = "---";
            if(admin != null){
                name = admin.getName();
            }
            int blog_cnt = categoryRepository.findBlogCountByCategoryId(c.getId());

            CategoryElaborateDetails categoryElaborateDetail = CategoryElaborateDetails.builder()
                    .id(c.getId().toString())
                    .name(c.getName())
                    .description(c.getDescription())
                    .createdByName(name)
                    .createdOn(new Date())
                    .blogCount(blog_cnt)
                    .build();
            categoryElaborateDetails.add(categoryElaborateDetail);
        }

        return categoryElaborateDetails;
    }

    public List<CategoryEntry> getAllCategoriesMiniDetails() {
        List<Category> categories  = categoryRepository.findAll();
        List<CategoryEntry> categoryEntryList = new ArrayList<>();

        for(Category c : categories){
            CategoryEntry categoryEntry = CategoryEntry.builder()
                                                       .id(c.getId().toString())
                                                       .name(c.getName())
                                                       .build();
            categoryEntryList.add(categoryEntry);
        }
        return categoryEntryList;
    }

    public CategoryElaborateDetails getCategoryElaborateDetails(String categoryId) {
        Category category = categoryRepository.findById(categoryId).orElse(null);
        if(category == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "category not found for this id");
        }

        Admin admin = adminRepository.findById(category.getCreatedById()).orElse(null);
        String name = "---";
        if(admin != null){
            name = admin.getName();
        }

        int blog_cnt = categoryRepository.findBlogCountByCategoryId(category.getId());

        return CategoryElaborateDetails.builder()
                .id(categoryId)
                .name(category.getName())
                .description(category.getDescription())
                .createdByName(name)
                .createdOn(new Date())
                .blogCount(blog_cnt)
                .build();

    }

    public CategoryEntry getCategoryMiniDetails(String categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "category not found"));

        return new CategoryEntry(
                categoryId,
                category.getName()
        );
    }

    // same as the delete category function, as soon as the update is done, return base api response
    public void updateCategory(String categoryId, UpdateCategoryRequest updateCategoryRequest) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "category not found"));

        category.setName(updateCategoryRequest.getUpdatedName());
        categoryRepository.save(category);
    }

    // after it's deletion, return the base api response from the controller
    public void deleteCategory(String categoryId){
        blogCategoryLinkService.deleteByCategoryId(categoryId);
        categoryRepository.deleteById(categoryId);
    }

    // description - give a list of all the blogs which have categories belonging to the list of category ids
    public List<BlogCardDetails> getBlogsOfCategories(CategoryIdListRequest categoryIdListRequest) {
        // find category info from cat_id
        List<String> categoryIds = categoryIdListRequest.getCategoryIds();
        List<Category> categoryList = categoryRepository.findCategoriesByIds(categoryIds);
        List<CategoryEntry> categoryEntryList = new ArrayList<>();
        for(Category c : categoryList){
            CategoryEntry categoryEntry = CategoryEntry.builder()
                                                       .id(c.getId().toString())
                                                       .name(c.getName())
                                                       .build();
            categoryEntryList.add(categoryEntry);
        }

        // find all blog id from b_c_link
        String idsString = categoryIds.stream()
                              .collect(Collectors.joining("','", "'", "'"));
        System.out.println(idsString);
        List<String> blogidList = categoryRepository.findBlogIdsByCategoryIds(categoryIds, categoryList.size());

        List<Blog> blogList = categoryRepository.findBlogsByIds(blogidList);

        List<BlogCardDetails> result = new ArrayList<>();

        for(Blog b : blogList){
            BlogCardDetails blogCardDetails = BlogCardDetails.builder()
                                                             .blogId(b.getId().toString())
                                                             .heading(b.getHeading())
                                                             .description(b.getDescription())
                                                             .imageUrl(b.getImageUrl())
                                                             .createdOn(b.getCreatedAt())
                                                             .categories(categoryEntryList)
                                                             .build();

            result.add(blogCardDetails);
        }
        return result;
    }

}
