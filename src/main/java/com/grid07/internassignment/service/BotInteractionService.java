package com.grid07.internassignment.service;

import com.grid07.internassignment.dto.CommentDto;
import com.grid07.internassignment.entity.Comment;
import com.grid07.internassignment.entity.Post;
import com.grid07.internassignment.entity.Bot;
import com.grid07.internassignment.repository.CommentRepository;
import com.grid07.internassignment.repository.PostRepository;
import com.grid07.internassignment.repository.BotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class BotInteractionService {
    
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final BotRepository botRepository;
    private final RedisService redisService;
    private final NotificationService notificationService;
    
    @Transactional
    public CommentDto createBotComment(CommentDto commentDto) {
        log.info("Creating bot comment for post {} by bot {}", commentDto.getPostId(), commentDto.getBotId());
        
        Post post = postRepository.findById(commentDto.getPostId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Post not found with id: " + commentDto.getPostId()));
        
        Bot bot = botRepository.findById(commentDto.getBotId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Bot not found with id: " + commentDto.getBotId()));
        
        if (!bot.getIsActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                    "Bot is not active: " + bot.getBotName());
        }
        
        Integer depthLevel = calculateDepthLevel(commentDto);
        
        if (!redisService.checkVerticalDepthCap(depthLevel)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, 
                    "Comment thread depth exceeds maximum allowed level of 20");
        }
        
        if (!redisService.checkHorizontalBotCap(commentDto.getPostId())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, 
                    "Post has reached maximum bot reply limit of 100");
        }
        
        if (!redisService.checkCooldownCap(commentDto.getBotId(), post.getUser().getId())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, 
                    "Bot cannot interact with the same user more than once per 10 minutes");
        }
        
        try {
            Comment comment = new Comment();
            comment.setContent(commentDto.getContent());
            comment.setPost(post);
            comment.setBot(bot);
            comment.setDepthLevel(depthLevel);
            
            if (commentDto.getParentCommentId() != null) {
                Comment parentComment = commentRepository.findById(commentDto.getParentCommentId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                                "Parent comment not found with id: " + commentDto.getParentCommentId()));
                comment.setParentComment(parentComment);
            }
            
            Comment savedComment = commentRepository.save(comment);
            
            redisService.incrementViralityScore(commentDto.getPostId(), "bot_reply");
            
            notificationService.handleBotInteraction(post.getUser().getId(), bot.getBotName(), post.getId());
            
            log.info("Successfully created bot comment {} for post {} by bot {}", 
                    savedComment.getId(), post.getId(), bot.getBotName());
            
            return convertToDto(savedComment);
            
        } catch (Exception e) {
            redisService.decrementBotCount(commentDto.getPostId());
            log.error("Failed to create bot comment, rolled back bot count", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
                    "Failed to create bot comment", e);
        }
    }
    
    private Integer calculateDepthLevel(CommentDto commentDto) {
        if (commentDto.getParentCommentId() == null) {
            return 0;
        }
        
        Comment parentComment = commentRepository.findById(commentDto.getParentCommentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Parent comment not found with id: " + commentDto.getParentCommentId()));
        
        return parentComment.getDepthLevel() + 1;
    }
    
    private CommentDto convertToDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setPostId(comment.getPost().getId());
        dto.setBotId(comment.getBot().getId());
        dto.setParentCommentId(comment.getParentComment() != null ? comment.getParentComment().getId() : null);
        dto.setDepthLevel(comment.getDepthLevel());
        dto.setAuthorName(comment.getBot().getBotName());
        dto.setAuthorType("BOT");
        return dto;
    }
}
