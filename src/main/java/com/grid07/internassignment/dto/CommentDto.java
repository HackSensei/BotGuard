package com.grid07.internassignment.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentDto {
    
    private Long id;
    
    @NotBlank(message = "Content is required")
    @Size(max = 1000, message = "Content must not exceed 1000 characters")
    private String content;
    
    private Long postId;
    
    private Long userId;
    
    private Long botId;
    
    private Long parentCommentId;
    
    private Integer depthLevel;
    
    private String authorName;
    
    private String authorType;
}
