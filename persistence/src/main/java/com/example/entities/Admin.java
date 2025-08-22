package com.example.entities;

import jakarta.persistence.Entity;
import lombok.*;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class Admin extends BaseEntity{
    private String name;
    private String email;
    private String password;
}
