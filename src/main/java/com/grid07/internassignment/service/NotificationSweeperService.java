package com.grid07.internassignment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationSweeperService {
    
    private final NotificationService notificationService;
    private final RedisTemplate<String, Object> redisTemplate;
    
    @Scheduled(fixedRate = 300000)
    public void sweepPendingNotifications() {
        log.info("Starting notification sweep - scanning for users with pending notifications");
        
        try {
            Set<String> keys = redisTemplate.keys("user:*:pending_notifs");
            
            if (keys == null || keys.isEmpty()) {
                log.debug("No pending notifications found");
                return;
            }
            
            int processedUsers = 0;
            for (String key : keys) {
                try {
                    Long userId = extractUserIdFromKey(key);
                    if (userId != null) {
                        notificationService.processPendingNotificationsForUser(userId);
                        processedUsers++;
                    }
                } catch (Exception e) {
                    log.error("Error processing notifications for key: {}", key, e);
                }
            }
            
            log.info("Notification sweep completed - processed {} users with pending notifications", processedUsers);
            
        } catch (Exception e) {
            log.error("Error during notification sweep", e);
        }
    }
    
    private Long extractUserIdFromKey(String key) {
        try {
            String[] parts = key.split(":");
            if (parts.length >= 2) {
                return Long.parseLong(parts[1]);
            }
        } catch (NumberFormatException e) {
            log.warn("Could not extract user ID from key: {}", key);
        }
        return null;
    }
}
