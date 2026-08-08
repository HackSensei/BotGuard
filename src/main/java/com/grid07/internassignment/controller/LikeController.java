package com.grid07.internassignment.controller;

import com.grid07.internassignment.service.PostService;
import com.grid07.internassignment.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class LikeController {
    
    private final PostService postService;
    private final RedisService redisService;
    
    @PostMapping("/{postId}/like")
    public ResponseEntity<Void> likePost(@PathVariable Long postId) {
        if (!postService.getPostById(postId).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        redisService.incrementViralityScore(postId, "human_like");
        return ResponseEntity.ok().build();
    }
}
