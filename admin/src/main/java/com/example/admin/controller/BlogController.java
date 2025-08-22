package com.example.admin.controller;

import com.example.admin.dto.internal.AdminJwtPayload;
import com.example.admin.services.AuthenticationService;
import com.example.dto.req.CreateBlogRequest;
import com.example.dto.req.UpdateBlogCategoriesRequest;
import com.example.dto.req.UpdateBlogContentRequest;
import com.example.services.BlogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/blog")
public class BlogController {
    private final BlogService blogService;
    private final AuthenticationService authenticationService;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateBlogRequest createBlogRequest, HttpServletRequest request) {
        AdminJwtPayload adminJwtPayload = authenticationService.authenticateRequest(request);
        String id = adminJwtPayload.getAdminId();
        return ResponseEntity.ok(blogService.create(createBlogRequest, id.toString()));
    }

    @GetMapping("/comments/{id}")
    public ResponseEntity<?> getAllComments(@PathVariable String id) {
        return ResponseEntity.ok(blogService.getAllComments(id));
    }

    // TODO : this is not working
    @GetMapping("/likes/{id}")
    public ResponseEntity<?> getUsersWhoLikedBlog(@PathVariable String id) {
        return ResponseEntity.ok(blogService.getUsersWhoLikedBlock(id));
    }

    //TODO : this is not working
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        blogService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/updateContent/{id}")
    public ResponseEntity<?> updateBlogContent(@PathVariable String id, @RequestBody UpdateBlogContentRequest updateBlogContentRequest) {
        blogService.updateBlogContent(id, updateBlogContentRequest);
        return ResponseEntity.ok().build();
    }

    // TODO : this is not working
    @PutMapping("/updateCategories/{id}")
    public ResponseEntity<?> updateBlogCategories(@PathVariable String id, @RequestBody UpdateBlogCategoriesRequest updateBlogCategoriesRequest) {
        blogService.updateBlogCategories(id, updateBlogCategoriesRequest);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchBlogs(@RequestParam String keyword) {
        return ResponseEntity.ok(blogService.searchBlogs(keyword));
    }

    @GetMapping
    public ResponseEntity<?> getAllBlog(){
        return ResponseEntity.ok(blogService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBlogById(@PathVariable String id) {
        return ResponseEntity.ok(blogService.getBlogById(id));
    }
}
