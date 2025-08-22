package com.example.controller;


import com.example.dto.req.CreateLikeRequest;
import com.example.services.LikeService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/like")
public class LikeController {
    private final LikeService likeService;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateLikeRequest createLikeRequest){
        return ResponseEntity.ok(likeService.toggle(createLikeRequest));
    }

}
