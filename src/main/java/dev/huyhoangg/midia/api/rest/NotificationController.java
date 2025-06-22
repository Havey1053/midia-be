package dev.huyhoangg.midia.api.rest;

import dev.huyhoangg.midia.business.notification.NotificationService;
import dev.huyhoangg.midia.business.user.UserCommonService;
import dev.huyhoangg.midia.domain.model.notification.Notification;
import dev.huyhoangg.midia.domain.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController()
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {
    private final UserCommonService userCommonService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<Map<String, List<Notification>>> getNotifications(Authentication authentication) {
        try {
            String userUid = userCommonService.getCurrentUserUid();
            Map<String, List<Notification>> notifications = notificationService.getNotificationBatch(userUid);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            log.error("Failed to get notifications: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(Authentication authentication) {
        try {
            String userUid = userCommonService.getCurrentUserUid();
            long count = notificationService.getUnreadNumber(userUid);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            log.error("Failed to get unread count: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable String notificationId) {
        try {
            notificationService.markAsRead(notificationId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Failed to mark notification as read: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(Authentication authentication) {
        try {
            String userUid = userCommonService.getCurrentUserUid();
            notificationService.markAsAllRead(userUid);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Failed to mark all notifications as read: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Notification> streamNotifications(Authentication authentication) {
        try {
            String userUid = userCommonService.getCurrentUserUid();
            log.info("User {} subscribing to notification stream", userUid);

            return notificationService.subscribeToNotifications(userUid)
                    .doOnNext(notification -> log.debug("Streaming notification to user {}: {}", userUid, notification.getId()))
                    .timeout(Duration.ofMinutes(30))
                    .doOnCancel(() -> log.info("User {} cancelled notification stream", userUid))
                    .doOnError(error -> log.error("Error in notification stream for user {}", userUid, error));
        } catch (Exception e) {
            log.error("Failed to start notification stream: {}", e.getMessage(), e);
            return Flux.error(e);
        }
    }
}
