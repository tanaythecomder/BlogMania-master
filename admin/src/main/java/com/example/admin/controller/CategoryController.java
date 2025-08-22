package com.example.admin.controller;
import com.example.admin.dto.internal.AdminJwtPayload;
import com.example.admin.services.AuthenticationService;
import com.example.dto.req.CategoryIdListRequest;
import com.example.dto.req.CreateCategoryRequest;
import com.example.dto.req.UpdateCategoryRequest;
import com.example.dto.res.BlogCardDetails;
import com.example.services.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/category")
public class CategoryController {
    private final CategoryService categoryService;
    private final AuthenticationService authenticationService;

    @Value("${auth.cookie.name}")
    private String cookie;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateCategoryRequest createCategoryRequest, HttpServletRequest request){
        AdminJwtPayload adminJwtPayload = authenticationService.authenticateRequest(request);
        String id = adminJwtPayload.getAdminId();
        return ResponseEntity.ok(categoryService.createCategory(createCategoryRequest, id.toString()));
    }

    @GetMapping("/mini-details")
    public ResponseEntity<?> getMiniDetails(){
        return ResponseEntity.ok(categoryService.getAllCategoriesMiniDetails());
    }

    @GetMapping("/elaborate-details")
    public ResponseEntity<?> getElaborateDetail(){
        return ResponseEntity.ok(categoryService.getAllCategoriesElaborateDetails());
    }

    @GetMapping("/mini-detail/{id}")
    public ResponseEntity<?> getMiniDetailById(@PathVariable String id){
        return ResponseEntity.ok(categoryService.getCategoryMiniDetails(id));
    }

    @GetMapping("/elaborate-details/{id}")
    public ResponseEntity<?>getElaborateDetailById(@PathVariable String id){
        return ResponseEntity.ok(categoryService.getCategoryElaborateDetails(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable String id, @RequestBody UpdateCategoryRequest updateCategoryRequest){
        categoryService.updateCategory(id, updateCategoryRequest);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable String id){
        categoryService.deleteCategory(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/blog-by-category")
    public ResponseEntity<?> getBlogsByCategories(@RequestBody CategoryIdListRequest categoryIdListRequest) {
        List<BlogCardDetails> blogs = categoryService.getBlogsOfCategories(categoryIdListRequest);
        return ResponseEntity.ok(blogs);
    }
}
