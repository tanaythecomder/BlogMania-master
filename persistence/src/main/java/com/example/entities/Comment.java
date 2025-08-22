package com.example.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.*;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Data
@EqualsAndHashCode(callSuper = true)
public class Comment extends BaseEntity{
    @Column(nullable = false)
    private String blogId;
    @Column(nullable = false)
    private String userId;
    @Column(nullable = false)
    private String body;
}
