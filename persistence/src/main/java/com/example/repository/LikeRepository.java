package com.example.repository;

import com.example.entities.Likes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<Likes, String> {
    List<Likes> findAllByUserId(String userId);
    List<Likes> findAllByBlogId(String blogId);


    Optional<Likes> findByBlogIdAndUserId(String blogId, String userId);
}
