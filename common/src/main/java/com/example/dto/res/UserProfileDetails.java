package com.example.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class UserProfileDetails {
    // this class can be accessed anywhere as it's a public and a static class
    // a new class is created to group all the social media links
    // we didn't do it in Users entity because it's a table, and it has a flat structure rather than nested objects
    //  is supported in mongodb
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = lombok.AccessLevel.PRIVATE)
    public static class SocialMediaLinks {
        String linkedin;
        String instagram;
        String facebook;
    }

    String name;
    String gender;
    String about;
    String email;
    Date createdOn;
    SocialMediaLinks socialMediaLinks;
}
