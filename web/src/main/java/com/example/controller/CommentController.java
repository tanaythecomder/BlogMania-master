package com.example.controller;

import com.example.dto.internal.BaseApiResponse;
import com.example.dto.req.CreateCommentRequest;
import com.example.dto.req.UpdateCommentBody;
import com.example.services.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/comment")
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateCommentRequest createCommentRequest){
        return ResponseEntity.ok(commentService.create(createCommentRequest));
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<?> edit(@PathVariable String commentId, @RequestBody UpdateCommentBody updateCommentBody){
        return ResponseEntity.ok(commentService.edit(commentId, updateCommentBody));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id){
        return ResponseEntity.ok(commentService.delete(id));
    }

}
