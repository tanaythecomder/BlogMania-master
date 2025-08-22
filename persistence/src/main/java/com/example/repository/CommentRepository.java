package com.example.repository;

import com.example.entities.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, String> {
    List<Comment> findAllByUserId(String userId);
    List<Comment> findAllByBlogId(String blogId);

}
