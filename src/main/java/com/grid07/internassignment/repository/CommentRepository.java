package com.grid07.internassignment.repository;

import com.grid07.internassignment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    List<Comment> findByPostIdOrderByCreatedAtAsc(Long postId);
    
    List<Comment> findByParentCommentIdOrderByCreatedAtAsc(Long parentCommentId);
    
    List<Comment> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<Comment> findByBotIdOrderByCreatedAtDesc(Long botId);
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.post.id = :postId AND c.bot IS NOT NULL")
    long countBotCommentsByPostId(@Param("postId") Long postId);
    
    @Query("SELECT MAX(c.depthLevel) FROM Comment c WHERE c.post.id = :postId")
    Integer findMaxDepthByPostId(@Param("postId") Long postId);
}
