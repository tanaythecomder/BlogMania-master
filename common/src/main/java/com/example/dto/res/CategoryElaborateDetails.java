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
public class CategoryElaborateDetails {
    private String id;
    private String name;
    private String description;
    private String createdByName;
    private Date createdOn;
    private Integer blogCount;
}
