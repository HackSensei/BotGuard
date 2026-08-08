package com.grid07.internassignment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String VIRALITY_SCORE_KEY_PREFIX = "post:%d:virality_score";
    private static final String BOT_COUNT_KEY_PREFIX = "post:%d:bot_count";
    private static final String COOLDOWN_KEY_PREFIX = "cooldown:bot_%d:human_%d";
    private static final String NOTIFICATION_COOLDOWN_PREFIX = "notif_cooldown:user_%d";
    private static final String PENDING_NOTIFICATIONS_PREFIX = "user:%d:pending_notifs";
    
    private static final int HORIZONTAL_BOT_CAP = 100;
    private static final int VERTICAL_DEPTH_CAP = 20;
    private static final int COOLDOWN_MINUTES = 10;
    private static final int NOTIFICATION_COOLDOWN_MINUTES = 15;
    
    public void incrementViralityScore(Long postId, String interactionType) {
        String key = String.format(VIRALITY_SCORE_KEY_PREFIX, postId);
        int increment = getInteractionScore(interactionType);
        redisTemplate.opsForValue().increment(key, increment);
        log.debug("Incremented virality score for post {} by {} points", postId, increment);
    }
    
    public Long getViralityScore(Long postId) {
        String key = String.format(VIRALITY_SCORE_KEY_PREFIX, postId);
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? Long.valueOf(value.toString()) : 0L;
    }
    
    public boolean checkHorizontalBotCap(Long postId) {
        String key = String.format(BOT_COUNT_KEY_PREFIX, postId);
        Long currentCount = redisTemplate.opsForValue().increment(key, 1);
        
        if (currentCount > HORIZONTAL_BOT_CAP) {
            redisTemplate.opsForValue().increment(key, -1);
            log.warn("Horizontal bot cap exceeded for post {}: {}/{}", postId, currentCount, HORIZONTAL_BOT_CAP);
            return false;
        }
        
        log.debug("Bot count for post {}: {}/{}", postId, currentCount, HORIZONTAL_BOT_CAP);
        return true;
    }
    
    public void decrementBotCount(Long postId) {
        String key = String.format(BOT_COUNT_KEY_PREFIX, postId);
        redisTemplate.opsForValue().increment(key, -1);
        log.debug("Decremented bot count for post {}", postId);
    }
    
    public boolean checkVerticalDepthCap(Integer depthLevel) {
        if (depthLevel > VERTICAL_DEPTH_CAP) {
            log.warn("Vertical depth cap exceeded: {} > {}", depthLevel, VERTICAL_DEPTH_CAP);
            return false;
        }
        return true;
    }
    
    public boolean checkCooldownCap(Long botId, Long humanId) {
        String key = String.format(COOLDOWN_KEY_PREFIX, botId, humanId);
        Boolean exists = redisTemplate.hasKey(key);
        
        if (Boolean.TRUE.equals(exists)) {
            log.warn("Cooldown active for bot {} and human {}", botId, humanId);
            return false;
        }
        
        redisTemplate.opsForValue().set(key, "active", COOLDOWN_MINUTES, TimeUnit.MINUTES);
        log.debug("Set cooldown for bot {} and human {} for {} minutes", botId, humanId, COOLDOWN_MINUTES);
        return true;
    }
    
    public boolean canSendNotification(Long userId) {
        String key = String.format(NOTIFICATION_COOLDOWN_PREFIX, userId);
        Boolean exists = redisTemplate.hasKey(key);
        
        if (Boolean.TRUE.equals(exists)) {
            return false;
        }
        
        redisTemplate.opsForValue().set(key, "active", NOTIFICATION_COOLDOWN_MINUTES, TimeUnit.MINUTES);
        return true;
    }
    
    public void addPendingNotification(Long userId, String notification) {
        String key = String.format(PENDING_NOTIFICATIONS_PREFIX, userId);
        redisTemplate.opsForList().rightPush(key, notification);
        log.debug("Added pending notification for user {}: {}", userId, notification);
    }
    
    public List<String> getPendingNotifications(Long userId) {
        String key = String.format(PENDING_NOTIFICATIONS_PREFIX, userId);
        List<Object> objects = redisTemplate.opsForList().range(key, 0, -1);
        return objects.stream().map(obj -> obj.toString()).toList();
    }
    
    public List<String> popAllPendingNotifications(Long userId) {
        String key = String.format(PENDING_NOTIFICATIONS_PREFIX, userId);
        List<Object> objects = redisTemplate.opsForList().range(key, 0, -1);
        redisTemplate.delete(key);
        return objects.stream().map(obj -> obj.toString()).toList();
    }
    
    public void clearPostData(Long postId) {
        redisTemplate.delete(String.format(VIRALITY_SCORE_KEY_PREFIX, postId));
        redisTemplate.delete(String.format(BOT_COUNT_KEY_PREFIX, postId));
        log.debug("Cleared Redis data for post {}", postId);
    }
    
    private int getInteractionScore(String interactionType) {
        return switch (interactionType.toLowerCase()) {
            case "bot_reply" -> 1;
            case "human_like" -> 20;
            case "human_comment" -> 50;
            default -> 1;
        };
    }
}
