package com.example.repository;

import com.example.entities.Blog;
import com.example.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, String> {

    @Query(value = """
            Select count(bc.blog_id) from
                        category as c
                        left join blog_category_link as bc
                        on c.id = ?1
                        group by c.id;
            """, nativeQuery = true)
    int findBlogCountByCategoryId(String id);


    @Query(value = """
            SELECT * FROM category 
            WHERE id IN (?1);
            """, nativeQuery = true)
    List<Category> findCategoriesByIds(List<String> ids);


    @Query("""
    SELECT bc.blogId
    FROM BlogCategoryLink bc
    WHERE bc.categoryId IN :ids
    GROUP BY bc.blogId
    HAVING COUNT(DISTINCT bc.categoryId) = :size
    """)
    List<String> findBlogIdsByCategoryIds(@Param("ids") List<String> ids, @Param("size") int size);

    @Query(value = """
            SELECT * FROM blog
            WHERE id IN (?1);
            """, nativeQuery = true)
    List<Blog> findBlogsByIds(List<String> ids);

}
