package com.example.dto.internal;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// move this to response package
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDetail {
    private String email;
    private String name;
    private String gender;
}
