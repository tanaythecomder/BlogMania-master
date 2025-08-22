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
public class CreateCategoryResponse {
    private String id;
    private String name;
    private String createdByName;
    private String description;
    private Date createdOn;
}
