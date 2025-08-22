package com.example.services;

import com.example.dto.internal.BlogDetails;
import com.example.dto.req.CreateBlogRequest;
import com.example.dto.req.UpdateBlogCategoriesRequest;
import com.example.dto.req.UpdateBlogContentRequest;
import com.example.dto.res.BlogCardDetails;
import com.example.dto.res.CategoryEntry;
import com.example.dto.res.CommentDetails;
import com.example.dto.res.UserEntry;
import com.example.entities.*;
import com.example.repository.*;
import com.example.utils.Mappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Log4j2
@Service
@RequiredArgsConstructor
public class BlogService {
    private final BlogRepository blogRepository;
    private final BlogCategoryLinkService blogCategoryLinkService;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final CategoryRepository categoryRepository;

    public Blog create(CreateBlogRequest createBlogRequest, String createdById){
        Blog blog = new Blog(
                null,
                createBlogRequest.getHeading(),
                createBlogRequest.getDescription(),
                createdById, createBlogRequest.getSlug(),
                createBlogRequest.getContent()
        );

        Blog savedBlog = blogRepository.save(blog);

        List<BlogCategoryLink> blogCategoryLinks = blogCategoryLinkService.registerBlogInCategories(savedBlog.getId().toString(), createBlogRequest.getCategories());
        log.info("[BLOG SERVICE] Saved blog category links {}, for blog with id {}", blogCategoryLinks, savedBlog.getId());

        return blog;
    }

    public List<CommentDetails> getAllComments(String blogId){
        Blog blog = blogRepository.findById(blogId).orElse(null);
        if(blog == null){
            return Collections.emptyList();
        }
        String blogName = blog.getHeading();
        List<Comment> comments = commentRepository.findAllByBlogId(blogId);
        List<String> userIds = comments.stream()
                                    .map(Comment::getUserId)
                                    .collect(Collectors.toList());

        List<Users>users = userRepository.findAllById(userIds);
        Map<String, String> userInformation =  users.stream()
                                                        .collect(Collectors.toMap(
                                                            Users::getId,
                                                            Users::getName
                                                        ));

        List<CommentDetails> result = new ArrayList<>();

        for(Comment comment : comments){
            CommentDetails commentDetails = CommentDetails.builder()
                    .commentId(comment.getId())
                    .blogId(blogId)
                    .blogName(blogName)
                    .userId(comment.getUserId())
                    .userName(userInformation.get(comment.getUserId()))
                    .content(comment.getBody())
                    .createdOn(comment.getCreatedAt())
                    .build();

            result.add(commentDetails);
        }
        return result;
    }


    public List<UserEntry> getUsersWhoLikedBlock(String blogId){
        List<Likes> likes = likeRepository.findAllByBlogId(blogId);
        List<String> userIds = likes.stream()
                .map(Likes::getUserId)
                .distinct()
                .collect(Collectors.toList());


        List<Users> users = userRepository.findAllById(userIds);
        List<UserEntry> userEntries = new ArrayList<>();

        Map<String,Date> userLikeMap = likes.stream()
                        .collect(Collectors.toMap(
                        Likes::getUserId,
                        Likes::getCreatedAt
                ));

        for(Users user : users){
            UserEntry userEntry = UserEntry.builder()
                    .userId(user.getId())
                    .userName(user.getName())
                    .createdOn(userLikeMap.get(user.getCreatedAt()))
                    .build();

            userEntries.add(userEntry);
        }
        return userEntries;
    }

    public void delete(String blogId){
        blogCategoryLinkService.deleteByBlogId(blogId);
        blogRepository.deleteById(blogId);
    }

    public void updateBlogContent(String blogId, UpdateBlogContentRequest updateBlogContentRequest){
        Blog blog = blogRepository.findById(blogId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "blog not found"));

        blog.setContent(updateBlogContentRequest.getUpdatedContent());
        blogRepository.save(blog);
    }

    public void updateBlogCategories(String blogId, UpdateBlogCategoriesRequest updateBlogCategoriesRequest){
        blogCategoryLinkService.deleteByBlogId(blogId);
        blogCategoryLinkService.registerBlogInCategories(blogId, updateBlogCategoriesRequest.getCategoryIds());
    }

    public List<BlogCardDetails> getAll(){
        List<BlogCardDetails> response = new ArrayList<>();

        List<Blog>blogs =  blogRepository.findAll();
        return null;
    }

    public List<Blog> searchBlogs(String keyword){
        return blogRepository.searchBlogs(keyword);
    }

    public BlogCardDetails getBlogById(String id) {
        Optional<Blog> optionalBlog = blogRepository.findById(id);
        Blog blog = optionalBlog.orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND,"blog does not exists for this id"));
        List<BlogCategoryLink> blogCategoryLinks =  blogCategoryLinkService.getAllByBlogId(id);

        blog.getCreatedAt().toString();
        List<String> categoryIds = blogCategoryLinks.stream()
                .map(BlogCategoryLink::getCategoryId) // Assuming getCategoryId() exists
                .collect(Collectors.toList());

        List<Category> categories = categoryRepository.findAllById(categoryIds);

        Map<String, Category> categoryIdToCategory = categories.stream()
                .collect(Collectors.toMap(Category::getId, category -> category));

        List<CategoryEntry> categoryEntries = categories.stream()
                .map(category -> new CategoryEntry(category.getId(), category.getName()))
                .collect(Collectors.toList());

        return Mappers.mapToBlogCardDetail(blog, categoryEntries);
    }
}
