package dev.huyhoangg.midia.business.notification;

import dev.huyhoangg.midia.domain.model.notification.Notification;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

public interface NotificationService {
    void createFollowNotification(String actorId, String recipientId);
    void createLikeNotification(String actorId, String recipientId, String postId);
    void createCommentNotification(String actorId, String recipientId, String postId);
    void createMentionNotification(String actorId, String recipientId, String postId);

    Map<String, List<Notification>> getNotificationBatch(String userId);
    List<Notification> getNotifications(String userId, int page, int size);
    long getUnreadNumber(String userId);

    void markAsRead(String notificationId);
    void markAsAllRead(String userId);

    void deleteFollowNotification(String actorId, String recipientId);
    void deleteLikeNotification(String actorId, String recipientId, String postId);
    void deleteMentionNotification(String actorId, String recipientId, String postId);

    Flux<Notification> subscribeToNotifications(String userId);
}
