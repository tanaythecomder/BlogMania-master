package com.example.services;

import com.example.dto.internal.BaseApiResponse;
import com.example.dto.req.CreateLikeRequest;
import com.example.entities.Likes;
import com.example.repository.LikeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LikeService {
    private final LikeRepository likeRepository;

    public BaseApiResponse toggle(CreateLikeRequest createLikeRequest){
        Likes like  = likeRepository.findByBlogIdAndUserId(createLikeRequest.getBlogId(), createLikeRequest.getUserId()).orElse(null);
        if(like == null){
            likeRepository.save(new Likes(createLikeRequest.getBlogId(), createLikeRequest.getUserId()));
        }
        else likeRepository.deleteById(like.getId());

        return new BaseApiResponse("like toggled successfully");
    }


}
