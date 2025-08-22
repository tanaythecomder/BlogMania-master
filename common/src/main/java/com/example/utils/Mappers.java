package com.example.utils;

import com.example.dto.res.BlogCardDetails;
import com.example.dto.res.CategoryEntry;
import com.example.dto.res.UserDetails;
import com.example.entities.Blog;
import com.example.entities.Category;
import com.example.entities.Users;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.Map;

@UtilityClass
public class Mappers {
    public UserDetails mapToUserDetails(Users user) {
        if(user == null){
            return null;
        }
        return UserDetails.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .about(user.getAbout())
                .createdOn(user.getCreatedAt())
                .linkedin(user.getLinkedin())
                .facebook(user.getFacebook())
                .instagram(user.getInstagram())
                .gender(user.getGender())
                .build();
    }

    public BlogCardDetails mapToBlogCardDetail(Blog blog, List<CategoryEntry> categoryEntries){
        if(blog == null){
            return null;
        }

        return BlogCardDetails.builder()
                .blogId(blog.getId())
                .imageUrl(blog.getImageUrl())
                .heading(blog.getHeading())
                .description(blog.getDescription())
                .createdOn(blog.getCreatedAt())
                .categories(categoryEntries)
                .build();
    }
}
