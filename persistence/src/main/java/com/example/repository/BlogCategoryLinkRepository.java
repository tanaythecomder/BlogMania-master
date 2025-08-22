package com.example.repository;

import com.example.entities.BlogCategoryLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface BlogCategoryLinkRepository extends JpaRepository<BlogCategoryLink, String> {
    List<BlogCategoryLink> findAllByBlogId(String blogId);


    @Query("SELECT b FROM BlogCategoryLink b WHERE b.blogId IN :blogIds")
    List<BlogCategoryLink> findAllByBlogId(@Param("blogIds") List<String> blogIds);

    @Query("SELECT DISTINCT b.categoryId FROM BlogCategoryLink b WHERE b.blogId IN :blogIds")
    List<String> findAllCategoryIdsByBlogId(@Param("blogIds") List<String> blogIds);

    @Query("""
            DELETE FROM BlogCategoryLink where id = :blogId
            """)
    void deleteByBlogId(@Param("blogId") String blogId);

    void deleteByCategoryId(String categoryId);
}
