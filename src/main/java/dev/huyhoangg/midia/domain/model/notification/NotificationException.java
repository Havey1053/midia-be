package dev.huyhoangg.midia.domain.model.notification;

public class NotificationException extends RuntimeException {
    
    public NotificationException(String message) {
        super(message);
    }
    
    public NotificationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static class UserNotFoundException extends NotificationException {
        public UserNotFoundException(String userId) {
            super("User not found: " + userId);
        }
    }
    
    public static class PostNotFoundException extends NotificationException {
        public PostNotFoundException(String postId) {
            super("Post not found: " + postId);
        }
    }
    
    public static class InvalidNotificationTypeException extends NotificationException {
        public InvalidNotificationTypeException(String type) {
            super("Invalid notification type: " + type);
        }
    }
    
    public static class NotificationCreationException extends NotificationException {
        public NotificationCreationException(String message, Throwable cause) {
            super("Failed to create notification: " + message, cause);
        }
    }
} 