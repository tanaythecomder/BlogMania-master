package com.example.services;

import com.example.entities.Blog;
import com.example.repository.*;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Log4j2
@ExtendWith(MockitoExtension.class)
class BlogServiceTest {

    @Mock
    private BlogRepository blogRepository;
    @Mock
    private BlogCategoryLinkService blogCategoryLinkService;
    @Mock
    private CommentRepository commentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private LikeRepository likeRepository;
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private BlogService blogService;

    @Test
    void searchBlogs_yieldsBlogsAsPerKeyword() {
        final String keyword = "keyword";
        final Blog blog = mock(Blog.class);
        final List<Blog> expectedBlogs = List.of(blog);

        when(blogRepository.searchBlogs(keyword)).thenReturn(expectedBlogs);

        List<Blog> blogList = blogService.searchBlogs(keyword);

        assertEquals(expectedBlogs, blogList);
    }

    @Test
    void getBlogById_throws_ResponseStatusException_whenBlogNotFound() {
        final String id = "some-random-id";

        when(blogRepository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> blogService.getBlogById(id));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("blog does not exists for this id", ex.getReason());
    }

    @Test
    void getBlogById_returnsBlogCardDetails_withNoCategory() {
        final String id = "some-random-id";
        final Date createdAt = new Date();
        final Blog blog = mock(Blog.class);

        when(blog.getCreatedAt()).thenReturn(createdAt);

        // all the mocks
        when(blogRepository.findById(id)).thenReturn(Optional.of(blog));
        when(blogCategoryLinkService.getAllByBlogId(id)).thenReturn(List.of());
        when(categoryRepository.findAllById(any())).thenReturn(List.of());

        blogService.getBlogById(id);
    }

}