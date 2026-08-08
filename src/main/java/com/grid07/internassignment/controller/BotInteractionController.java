package com.grid07.internassignment.controller;

import com.grid07.internassignment.dto.CommentDto;
import com.grid07.internassignment.service.BotInteractionService;
import com.grid07.internassignment.service.RedisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bot-interactions")
@RequiredArgsConstructor
public class BotInteractionController {
    
    private final BotInteractionService botInteractionService;
    private final RedisService redisService;
    
    @PostMapping("/comment")
    public ResponseEntity<CommentDto> createBotComment(@Valid @RequestBody CommentDto commentDto) {
        if (commentDto.getBotId() == null) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            CommentDto createdComment = botInteractionService.createBotComment(commentDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdComment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
    }
    
    @GetMapping("/post/{postId}/virality-score")
    public ResponseEntity<Long> getViralityScore(@PathVariable Long postId) {
        Long score = redisService.getViralityScore(postId);
        return ResponseEntity.ok(score);
    }
    
    @GetMapping("/post/{postId}/bot-count")
    public ResponseEntity<String> getBotCount(@PathVariable Long postId) {
        return ResponseEntity.ok("Bot count tracking is handled internally by Redis");
    }
}
