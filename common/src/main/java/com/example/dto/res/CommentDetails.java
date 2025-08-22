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
public class CommentDetails {
    private String commentId;
    private String blogId;
    private String blogName;
    private String userId;
    private String userName;
    private String content;
    private Date createdOn;
    // TODO : add created on
}
