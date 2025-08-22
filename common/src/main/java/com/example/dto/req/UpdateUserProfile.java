package com.example.dto.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

/*
* Fields of this object can be null, only update those fields in the database for which there is a non null value
* */
@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class UpdateUserProfile {
    String name;
    String about;
    String linkedin;
    String instagram;
    String facebook;
}
