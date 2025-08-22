package com.example.services;

import com.example.dto.internal.BaseApiResponse;
import com.example.dto.req.CreateCommentRequest;
import com.example.dto.req.UpdateCommentBody;
import com.example.entities.Comment;
import com.example.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;

    public BaseApiResponse create(CreateCommentRequest createCommentRequest){
        Comment comment = new Comment(createCommentRequest.getBlogId(), createCommentRequest.getUserId(), createCommentRequest.getBody());
        String id = commentRepository.save(comment).getId();
        return new BaseApiResponse("comment create successfully with id:" + id);
    }

    public BaseApiResponse edit(String commentId, UpdateCommentBody updateCommentBody){
        Comment comment = commentRepository.findById(commentId).orElseThrow(
                ()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "comment does not exists"));

        comment.setBody(updateCommentBody.getUpdatedBody());
        commentRepository.save(comment);

        return new BaseApiResponse("comment updated successfully");
    }

    public BaseApiResponse delete(String id){
        commentRepository.deleteById(id);
        return new BaseApiResponse("comment delete successfully");
    }
}
