package com.example.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlogCardDetails {
    private String blogId;
    private String heading;
    private String description;
    private String imageUrl;
    private Date createdOn;
    // the categories of this particular blog
    private List<CategoryEntry> categories;
}
