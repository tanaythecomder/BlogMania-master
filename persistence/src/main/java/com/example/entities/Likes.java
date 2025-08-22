package com.example.entities;

import com.fasterxml.jackson.core.io.JsonStringEncoder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.*;

import java.util.UUID;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
public class Likes extends BaseEntity{
    @Column(nullable = false)
    private String blogId;
    @Column(nullable = false)
    private String userId;
}
