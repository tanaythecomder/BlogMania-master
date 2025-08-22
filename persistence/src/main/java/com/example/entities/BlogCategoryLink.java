package com.example.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.*;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class BlogCategoryLink extends BaseEntity {
    @Column(nullable = false)
    private String blogId;
    @Column(nullable = false)
    private String categoryId;
}

