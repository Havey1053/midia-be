package dev.huyhoangg.midia.business.notification;

import dev.huyhoangg.midia.domain.model.notification.Notification;
import dev.huyhoangg.midia.domain.model.notification.NotificationException;
import dev.huyhoangg.midia.domain.model.post.Post;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.repository.notification.NotificationRepository;
import dev.huyhoangg.midia.domain.repository.post.PostRepository;
import dev.huyhoangg.midia.domain.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;

    private final Map<String, Sinks.Many<Notification>> activeSubscribers = new ConcurrentHashMap<>();

    @Override
    public void createFollowNotification(String actorId, String recipientId) {
        try {
        if (actorId.equals(recipientId)) return;

        if (notificationRepository.existsByActorAndRecipientAndType(actorId, recipientId, "FOLLOW")) {
            return;
        }

            User actor = userRepository.findById(actorId)
                    .orElseThrow(() -> new NotificationException("Actor user not found: " + actorId));
            User recipient = userRepository.findById(recipientId)
                    .orElseThrow(() -> new NotificationException("Recipient user not found: " + recipientId));

        Notification notification = Notification.builder()
                .id(UUID.randomUUID().toString())
                .type("FOLLOW")
                .actor(actor)
                .recipient(recipient)
                .message("started following you.")
                .isRead(false)
                .createdAt(Instant.now())
                .build();

        Notification saved = notificationRepository.save(notification);

        emitNotificationToUser(recipientId, saved);

        log.info("Created follow notification from {} to {}", actorId, recipientId);
        } catch (NotificationException e) {
            log.error("Failed to create follow notification from {} to {}: {}", actorId, recipientId, e.getMessage(), e);
        }
    }

    @Override
    public void createLikeNotification(String actorId, String recipientId, String postId) {
        try {
        if (actorId.equals(recipientId)) return;

            if (notificationRepository.existsByActorAndRecipientAndType(actorId, recipientId, "LIKE")) {
                return;
            }

            User actor = userRepository.findById(actorId)
                    .orElseThrow(() -> new NotificationException("Actor user not found: " + actorId));
            User recipient = userRepository.findById(recipientId)
                    .orElseThrow(() -> new NotificationException("Recipient user not found: " + recipientId));
            Post post = postRepository.findById(postId)
                    .orElseThrow(() -> new NotificationException("Post not found: " + postId));

        Notification notification = Notification.builder()
                .id(UUID.randomUUID().toString())
                .type("LIKE")
                .actor(actor)
                .recipient(recipient)
                .post(post)
                .message("liked your post.")
                .isRead(false)
                .createdAt(Instant.now())
                .build();

        Notification saved = notificationRepository.save(notification);

        emitNotificationToUser(recipientId, saved);

        log.info("Created like notification from {} to {} for post {}", actorId, recipientId, postId);
        } catch (NotificationException e) {
            log.error("Failed to create like notification from {} to {} for post {}: {}", actorId, recipientId, postId, e.getMessage(), e);
        }
    }

    @Override
    public void createCommentNotification(String actorId, String recipientId, String postId) {
        try {
        if (actorId.equals(recipientId)) return;

            User actor = userRepository.findById(actorId)
                    .orElseThrow(() -> new NotificationException("Actor user not found: " + actorId));
            User recipient = userRepository.findById(recipientId)
                    .orElseThrow(() -> new NotificationException("Recipient user not found: " + recipientId));
            Post post = postRepository.findById(postId)
                    .orElseThrow(() -> new NotificationException("Post not found: " + postId));

        Notification notification = Notification.builder()
                .id(UUID.randomUUID().toString())
                .type("COMMENT")
                .actor(actor)
                .recipient(recipient)
                .post(post)
                .message("commented on your post.")
                .isRead(false)
                .createdAt(Instant.now())
                .build();

        Notification saved = notificationRepository.save(notification);

        emitNotificationToUser(recipientId, saved);

            log.info("Created comment notification from {} to {} for post {}", actorId, recipientId, postId);
        } catch (NotificationException e) {
            log.error("Failed to create comment notification from {} to {} for post {}: {}", actorId, recipientId, postId, e.getMessage(), e);
        }
    }

    @Override
    public void createMentionNotification(String actorId, String recipientId, String postId) {
        try {
            if (actorId.equals(recipientId)) return;

            User actor = userRepository.findById(actorId)
                    .orElseThrow(() -> new NotificationException("Actor user not found: " + actorId));
            User recipient = userRepository.findById(recipientId)
                    .orElseThrow(() -> new NotificationException("Recipient user not found: " + recipientId));
            Post post = postRepository.findById(postId)
                    .orElseThrow(() -> new NotificationException("Post not found: " + postId));

            Notification notification = Notification.builder()
                    .id(UUID.randomUUID().toString())
                    .type("MENTION")
                    .actor(actor)
                    .recipient(recipient)
                    .post(post)
                    .message("mentioned you in a post.")
                    .isRead(false)
                    .createdAt(Instant.now())
                    .build();

            Notification saved = notificationRepository.save(notification);

            emitNotificationToUser(recipientId, saved);

            log.info("Created mention notification from {} to {} for post {}", actorId, recipientId, postId);
        } catch (NotificationException e) {
            log.error("Failed to create mention notification from {} to {} for post {}: {}", actorId, recipientId, postId, e.getMessage(), e);
        }
    }

    @Override
    public Map<String, List<Notification>> getNotificationBatch(String userId) {
        List<Notification> notifications = notificationRepository.findByRecipientId(userId, 100, 0);
        return groupNotificationsByTime(notifications);
    }

    @Override
    public List<Notification> getNotifications(String userId, int page, int size) {
        return notificationRepository.findByRecipientId(userId, size, page * size);
    }

    @Override
    public long getUnreadNumber(String userId) {
        return notificationRepository.countUnreadByRecipientId(userId);
    }

    @Override
    public void markAsRead(String notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    @Override
    public void markAsAllRead(String userId) {
        notificationRepository.markAsReadByRecipientId(userId);
    }

    @Override
    public void deleteFollowNotification(String actorId, String recipientId) {
        notificationRepository.deleteByActorAndRecipientAndType(actorId, recipientId, "FOLLOW");
    }

    @Override
    public void deleteLikeNotification(String actorId, String recipientId, String postId) {
        notificationRepository.deleteByActorAndRecipientAndType(actorId, recipientId, "LIKE");
    }

    @Override
    public void deleteMentionNotification(String actorId, String recipientId, String postId) {
        notificationRepository.deleteByActorAndRecipientAndType(actorId, recipientId, "MENTION");
    }

    @Override
    public Flux<Notification> subscribeToNotifications(String userId) {
        // Create a sink for this user if not exists
        Sinks.Many<Notification> sink = activeSubscribers.computeIfAbsent(userId,
                k -> Sinks.many().multicast().onBackpressureBuffer());

        // Poll for new notifications every 10 seconds using DGraph queries (reduced frequency)
        Flux<Notification> pollingFlux = Flux.interval(Duration.ofSeconds(10))
                .flatMap(tick -> {
                    try {
                        // Get timestamp from 15 seconds ago to catch recent notifications
                        Instant fifteenSecondsAgo = Instant.now().minusSeconds(15);
                        List<Notification> newNotifications =
                                notificationRepository.findNotificationAfterTimestamp(userId, fifteenSecondsAgo);
                        return Flux.fromIterable(newNotifications);
                    } catch (Exception e) {
                        log.error("Error polling notifications for user {}", userId, e);
                        return Flux.empty();
                    }
                })
                .distinct(Notification::getId)
                .onErrorContinue((error, obj) -> {
                    log.error("Error in polling flux for user {}: {}", userId, error.getMessage());
                });

        // Combine real-time emissions with polling fallback
        return Flux.merge(sink.asFlux(), pollingFlux)
                .doOnCancel(() -> {
                    log.info("User {} unsubscribed from notifications", userId);
                    activeSubscribers.remove(userId);
                })
                .doOnError(error -> {
                    log.error("Error in notification subscription for user {}", userId, error);
                    activeSubscribers.remove(userId);
                })
                .onErrorContinue((error, obj) -> {
                    log.error("Continuing after error in notification stream for user {}: {}", userId, error.getMessage());
                });
    }

    private void emitNotificationToUser(String userId, Notification notification) {
        Sinks.Many<Notification> sink = activeSubscribers.get(userId);
        if (sink != null) {
            Sinks.EmitResult result = sink.tryEmitNext(notification);
            if (result.isFailure()) {
                log.warn("Failed to emit notification to user {}: {}", userId, result);
            }
        }
    }

    private Map<String, List<Notification>> groupNotificationsByTime(List<Notification> notifications) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime yesterday = now.minusDays(1);
        LocalDateTime oneWeekAgo = now.minusDays(7);

        Map<String, List<Notification>> grouped = new LinkedHashMap<>();
        grouped.put("yesterday", new ArrayList<>());
        grouped.put("thisWeek", new ArrayList<>());
        grouped.put("earlier", new ArrayList<>());

        for (Notification notification : notifications) {
            LocalDateTime notificationTime = LocalDateTime.ofInstant(notification.getCreatedAt(), ZoneId.systemDefault());

            if (notificationTime.isAfter(yesterday)) {
                grouped.get("yesterday").add(notification);
            } else if (notificationTime.isAfter(oneWeekAgo)) {
                grouped.get("thisWeek").add(notification);
            } else {
                grouped.get("earlier").add(notification);
            }
        }

        return grouped;
    }
}
