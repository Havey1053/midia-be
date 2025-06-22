package dev.huyhoangg.midia.api.graphql.notification;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.InputArgument;
import dev.huyhoangg.midia.business.notification.NotificationService;
import dev.huyhoangg.midia.domain.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;

@DgsComponent
@RequiredArgsConstructor
public class NotificationMutation {
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private static final Logger log = LoggerFactory.getLogger(NotificationMutation.class);

    @DgsMutation
    @PreAuthorize("isAuthenticated()")
    public boolean markNotificationAsRead(@InputArgument String id) {
        try {
            if (id == null || id.trim().isEmpty()) {
                throw new RuntimeException("Notification ID cannot be null or empty");
            }
            
            notificationService.markAsRead(id);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Failed to mark notification as read: " + e.getMessage(), e);
        }
    }

    @DgsMutation
    @PreAuthorize("isAuthenticated()")
    public boolean markAllNotificationsAsRead() {
        try {
            String userUid = getCurrentUserUid();
            if (userUid == null || userUid.trim().isEmpty()) {
                throw new RuntimeException("User ID cannot be null or empty");
            }
            
            notificationService.markAsAllRead(userUid);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Failed to mark all notifications as read: " + e.getMessage(), e);
        }
    }

    @DgsMutation
    public boolean createFollowNotification(@InputArgument String actorId, @InputArgument String recipientId) {
        try {
            if (actorId == null || actorId.trim().isEmpty()) {
                throw new RuntimeException("Actor ID cannot be null or empty");
            }
            if (recipientId == null || recipientId.trim().isEmpty()) {
                throw new RuntimeException("Recipient ID cannot be null or empty");
            }
            
            notificationService.createFollowNotification(actorId, recipientId);
            log.info("Created follow notification from {} to {}", actorId, recipientId);
            return true;
        } catch (Exception e) {
            log.error("Failed to create follow notification: {}", e.getMessage(), e);
            return false;
        }
    }

    @DgsMutation
    public boolean createLikeNotification(@InputArgument String actorId, @InputArgument String recipientId, @InputArgument String postId) {
        try {
            if (actorId == null || actorId.trim().isEmpty()) {
                throw new RuntimeException("Actor ID cannot be null or empty");
            }
            if (recipientId == null || recipientId.trim().isEmpty()) {
                throw new RuntimeException("Recipient ID cannot be null or empty");
            }
            if (postId == null || postId.trim().isEmpty()) {
                throw new RuntimeException("Post ID cannot be null or empty");
            }
            
            notificationService.createLikeNotification(actorId, recipientId, postId);
            log.info("Created like notification from {} to {} for post {}", actorId, recipientId, postId);
            return true;
        } catch (Exception e) {
            log.error("Failed to create like notification: {}", e.getMessage(), e);
            return false;
        }
    }

    @DgsMutation
    public boolean createCommentNotification(@InputArgument String actorId, @InputArgument String recipientId, @InputArgument String postId) {
        try {
            if (actorId == null || actorId.trim().isEmpty()) {
                throw new RuntimeException("Actor ID cannot be null or empty");
            }
            if (recipientId == null || recipientId.trim().isEmpty()) {
                throw new RuntimeException("Recipient ID cannot be null or empty");
            }
            if (postId == null || postId.trim().isEmpty()) {
                throw new RuntimeException("Post ID cannot be null or empty");
            }
            
            notificationService.createCommentNotification(actorId, recipientId, postId);
            log.info("Created comment notification from {} to {} for post {}", actorId, recipientId, postId);
            return true;
        } catch (Exception e) {
            log.error("Failed to create comment notification: {}", e.getMessage(), e);
            return false;
        }
    }

    @DgsMutation
    public boolean createMentionNotification(@InputArgument String actorId, @InputArgument String recipientId, @InputArgument String postId) {
        try {
            if (actorId == null || actorId.trim().isEmpty()) {
                throw new RuntimeException("Actor ID cannot be null or empty");
            }
            if (recipientId == null || recipientId.trim().isEmpty()) {
                throw new RuntimeException("Recipient ID cannot be null or empty");
            }
            if (postId == null || postId.trim().isEmpty()) {
                throw new RuntimeException("Post ID cannot be null or empty");
            }
            
            notificationService.createMentionNotification(actorId, recipientId, postId);
            log.info("Created mention notification from {} to {} for post {}", actorId, recipientId, postId);
            return true;
        } catch (Exception e) {
            log.error("Failed to create mention notification: {}", e.getMessage(), e);
            return false;
        }
    }

    private String getCurrentUserUid() {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            if (username == null || username.trim().isEmpty()) {
                throw new RuntimeException("Username cannot be null or empty");
            }
            
            var user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found for username: " + username));
            
            String uid = user.getUid();
            if (uid == null || uid.trim().isEmpty()) {
                throw new RuntimeException("User UID not found for username: " + username);
            }
            
            return uid;
        } catch (Exception e) {
            throw new RuntimeException("Failed to get current user UID: " + e.getMessage(), e);
        }
    }
} 