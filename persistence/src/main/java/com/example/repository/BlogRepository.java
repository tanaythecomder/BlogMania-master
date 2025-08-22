package com.example.repository;

import com.example.entities.Blog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BlogRepository extends JpaRepository<Blog, String> {

    @Query("""
            SELECT b FROM Blog b WHERE LOWER(b.heading)
            LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Blog> searchBlogs(@Param("keyword") String keyword);

}
