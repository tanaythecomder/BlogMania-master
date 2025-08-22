package com.example.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BlogCommentView {
    private String commentId;
    private String content;
    private String userId;
    private String userName;
    private Date createdOn;
    private boolean isCommentOfSelf;
}
