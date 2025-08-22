package com.example.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDetails {
    private String userId;
    private String name;
    private String gender;
    private String about;
    private String email;
    private String linkedin;
    private String instagram;
    private String facebook;
    private Date createdOn;
}
