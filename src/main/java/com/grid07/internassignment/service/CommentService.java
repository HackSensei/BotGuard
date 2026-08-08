package com.grid07.internassignment.service;

import com.grid07.internassignment.dto.CommentDto;
import com.grid07.internassignment.entity.Comment;
import com.grid07.internassignment.entity.Post;
import com.grid07.internassignment.entity.User;
import com.grid07.internassignment.entity.Bot;
import com.grid07.internassignment.repository.CommentRepository;
import com.grid07.internassignment.repository.PostRepository;
import com.grid07.internassignment.repository.UserRepository;
import com.grid07.internassignment.repository.BotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {
    
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final BotRepository botRepository;
    private final RedisService redisService;
    
    public CommentDto createComment(CommentDto commentDto) {
        Post post = postRepository.findById(commentDto.getPostId())
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + commentDto.getPostId()));
        
        Comment comment = new Comment();
        comment.setContent(commentDto.getContent());
        comment.setPost(post);
        
        if (commentDto.getUserId() != null) {
            User user = userRepository.findById(commentDto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + commentDto.getUserId()));
            comment.setUser(user);
        }
        
        if (commentDto.getBotId() != null) {
            Bot bot = botRepository.findById(commentDto.getBotId())
                    .orElseThrow(() -> new RuntimeException("Bot not found with id: " + commentDto.getBotId()));
            comment.setBot(bot);
        }
        
        if (commentDto.getParentCommentId() != null) {
            Comment parentComment = commentRepository.findById(commentDto.getParentCommentId())
                    .orElseThrow(() -> new RuntimeException("Parent comment not found with id: " + commentDto.getParentCommentId()));
            comment.setParentComment(parentComment);
            comment.setDepthLevel(parentComment.getDepthLevel() + 1);
        } else {
            comment.setDepthLevel(0);
        }
        
        Comment savedComment = commentRepository.save(comment);
        
        if (commentDto.getUserId() != null) {
            redisService.incrementViralityScore(commentDto.getPostId(), "human_comment");
        }
        
        return convertToDto(savedComment);
    }
    
    public Optional<CommentDto> getCommentById(Long id) {
        return commentRepository.findById(id)
                .map(this::convertToDto);
    }
    
    public List<CommentDto> getCommentsByPostId(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<CommentDto> getCommentsByParentCommentId(Long parentCommentId) {
        return commentRepository.findByParentCommentIdOrderByCreatedAtAsc(parentCommentId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public void deleteComment(Long id) {
        if (!commentRepository.existsById(id)) {
            throw new RuntimeException("Comment not found with id: " + id);
        }
        commentRepository.deleteById(id);
    }
    
    private CommentDto convertToDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setPostId(comment.getPost().getId());
        dto.setUserId(comment.getUser() != null ? comment.getUser().getId() : null);
        dto.setBotId(comment.getBot() != null ? comment.getBot().getId() : null);
        dto.setParentCommentId(comment.getParentComment() != null ? comment.getParentComment().getId() : null);
        dto.setDepthLevel(comment.getDepthLevel());
        
        if (comment.getUser() != null) {
            dto.setAuthorName(comment.getUser().getUsername());
            dto.setAuthorType("USER");
        } else if (comment.getBot() != null) {
            dto.setAuthorName(comment.getBot().getBotName());
            dto.setAuthorType("BOT");
        }
        
        return dto;
    }
}
