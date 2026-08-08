package com.grid07.internassignment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final RedisService redisService;
    
    public void handleBotInteraction(Long userId, String botName, Long postId) {
        log.debug("Handling bot interaction for user {} by bot {} on post {}", userId, botName, postId);
        
        boolean canSendImmediate = redisService.canSendNotification(userId);
        
        String notification = String.format("Bot %s replied to your post", botName);
        
        if (canSendImmediate) {
            log.info("Push Notification Sent to User {}: {}", userId, notification);
        } else {
            redisService.addPendingNotification(userId, notification);
            log.debug("Added pending notification for user {}: {}", userId, notification);
        }
    }
    
    public void processPendingNotifications() {
        log.info("Processing pending notifications for all users");
        log.debug("CRON sweeper executed - pending notifications processing");
    }
    
    public void processPendingNotificationsForUser(Long userId) {
        List<String> pendingNotifications = redisService.popAllPendingNotifications(userId);
        
        if (!pendingNotifications.isEmpty()) {
            String summarizedNotification;
            if (pendingNotifications.size() == 1) {
                summarizedNotification = pendingNotifications.get(0);
            } else {
                String firstBot = extractBotName(pendingNotifications.get(0));
                summarizedNotification = String.format("Summarized Push Notification: Bot %s and [%d] others interacted with your posts.", 
                        firstBot, pendingNotifications.size() - 1);
            }
            
            log.info("Summarized Push Notification: {}", summarizedNotification);
        }
    }
    
    private String extractBotName(String notification) {
        if (notification.startsWith("Bot ") && notification.contains(" replied to your post")) {
            return notification.substring(4, notification.indexOf(" replied"));
        }
        return "Unknown";
    }
}
