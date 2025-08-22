package com.example.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Data
@EqualsAndHashCode(callSuper = true)
public class Users extends BaseEntity{

    @Column(nullable = false)
    private String name;
    private String gender;
    private String about;

    @Email(message = "email should be valid")
    @Column(nullable = false, unique = true)
    private String email;

    private String password;

    private String linkedin;
    private String instagram;
    private String facebook;

}
