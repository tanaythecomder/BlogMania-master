package com.example.dto.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateBlogRequest {
    private String heading;
    private String description;
    private String content;
    private String slug;
    private List<String> categories;
}
