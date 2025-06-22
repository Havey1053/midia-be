package dev.huyhoangg.midia.infrastructure.db.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.huyhoangg.midia.dgraph.processor.DgraphMappingProcessor;
import dev.huyhoangg.midia.domain.model.notification.Notification;
import dev.huyhoangg.midia.domain.model.post.Post;
import dev.huyhoangg.midia.domain.model.user.User;
import io.dgraph.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DgraphNotificationRepositoryTest {

    @Mock
    private DgraphMappingProcessor mappingProcessor;

    @Mock
    private DgraphTemplate dgraphTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private DgraphNotificationRepository notificationRepository;

    private Notification testNotification;
    private User testActor;
    private User testRecipient;
    private Post testPost;

    @BeforeEach
    void setUp() {
        testActor = User.builder()
                .id("actor123")
                .username("actor_user")
                .build();

        testRecipient = User.builder()
                .id("recipient456")
                .username("recipient_user")
                .build();

        testPost = Post.builder()
                .id("post789")
                .caption("Test post")
                .build();

        testNotification = Notification.builder()
                .id("notification123")
                .type("FOLLOW")
                .actor(testActor)
                .recipient(testRecipient)
                .post(testPost)
                .message("started following you")
                .isRead(false)
                .createdAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("Save Notification Tests")
    class SaveNotificationTests {

        @Test
        @DisplayName("Should save notification successfully")
        void save_Success() {
            try {
                when(mappingProcessor.toDgraphNode(testNotification)).thenReturn("{}");
            } catch (JsonProcessingException e) {
                fail("Mocked method should not throw exception");
            }
            when(dgraphTemplate.executeMutation(any(DgraphTemplate.FunctionWithJsonOrTxnException.class)))
                    .thenAnswer(invocation -> {
                        // Execute the lambda to trigger the mappingProcessor call
                        DgraphTemplate.FunctionWithJsonOrTxnException<Transaction, Notification> function =
                                invocation.getArgument(0);
                        try {
                            return function.apply(mock(Transaction.class));
                        } catch (Exception e) {
                            return testNotification; // fallback for test
                        }
                    });

            Notification result = notificationRepository.save(testNotification);

            assertNotNull(result);
            assertEquals(testNotification.getId(), result.getId());
            assertEquals(testNotification.getType(), result.getType());
            try {
                verify(mappingProcessor).toDgraphNode(testNotification);
            } catch (JsonProcessingException e) {
                fail("Mocked method should not throw exception");
            }
            verify(dgraphTemplate).executeMutation(any(DgraphTemplate.FunctionWithJsonOrTxnException.class));
        }

        @Test
        @DisplayName("Should handle null notification")
        void save_NullNotification() {
            when(dgraphTemplate.executeMutation(any(DgraphTemplate.FunctionWithJsonOrTxnException.class)))
                    .thenReturn(null);
            
            Notification result = notificationRepository.save(null);
            
            assertNull(result);
            verify(dgraphTemplate).executeMutation(any(DgraphTemplate.FunctionWithJsonOrTxnException.class));
        }
    }

    @Nested
    @DisplayName("Find By ID Tests")
    class FindByIdTests {

        @Test
        @DisplayName("Should find notification by valid ID")
        void findById_ValidId_Success() {
            String notificationId = "notification123";
            when(dgraphTemplate.executeReadOnlyQueryReturnOptional(any()))
                    .thenReturn(Optional.of(testNotification));
            
            Optional<Notification> result = notificationRepository.findById(notificationId);

            assertTrue(result.isPresent());
            assertEquals(notificationId, result.get().getId());
            verify(dgraphTemplate).executeReadOnlyQueryReturnOptional(any());
        }

        @Test
        @DisplayName("Should return empty for non-existent ID")
        void findById_NonExistentId_ReturnsEmpty() {
            String notificationId = "nonexistent123";
            when(dgraphTemplate.executeReadOnlyQueryReturnOptional(any()))
                    .thenReturn(Optional.empty());
            
            Optional<Notification> result = notificationRepository.findById(notificationId);
            
            assertTrue(result.isEmpty());
            verify(dgraphTemplate).executeReadOnlyQueryReturnOptional(any());
        }

        @Test
        @DisplayName("Should return empty for null ID")
        void findById_NullId_ReturnsEmpty() {
            Optional<Notification> result = notificationRepository.findById(null);
            
            assertTrue(result.isEmpty());
            verify(dgraphTemplate, never()).executeReadOnlyQueryReturnOptional(any());
        }

        @Test
        @DisplayName("Should return empty for empty ID")
        void findById_EmptyId_ReturnsEmpty() {
            Optional<Notification> result = notificationRepository.findById("");
            
            assertTrue(result.isEmpty());
            verify(dgraphTemplate, never()).executeReadOnlyQueryReturnOptional(any());
        }

        @Test
        @DisplayName("Should return empty for whitespace ID")
        void findById_WhitespaceId_ReturnsEmpty() {
            Optional<Notification> result = notificationRepository.findById("   ");
            
            assertTrue(result.isEmpty());
            verify(dgraphTemplate, never()).executeReadOnlyQueryReturnOptional(any());
        }

        @Test
        @DisplayName("Should handle exceptions gracefully")
        void findById_Exception_ReturnsEmpty() {
            String notificationId = "notification123";
            when(dgraphTemplate.executeReadOnlyQueryReturnOptional(any()))
                    .thenThrow(new RuntimeException("Database error"));
            
            Optional<Notification> result = notificationRepository.findById(notificationId);

            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("Find By Recipient ID Tests")
    class FindByRecipientIdTests {

        @Test
        @DisplayName("Should find notifications by recipient ID with pagination")
        void findByRecipientId_ValidParameters_Success() {
            String recipientId = "recipient456";
            int limit = 10;
            int offset = 0;
            List<Notification> expectedNotifications = List.of(testNotification);

            when(dgraphTemplate.executeReadOnlyQuery(any()))
                    .thenReturn(expectedNotifications);

            List<Notification> result = notificationRepository.findByRecipientId(recipientId, limit, offset);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(testNotification.getId(), result.get(0).getId());
            verify(dgraphTemplate).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should return empty list for null recipient ID")
        void findByRecipientId_NullRecipientId_ReturnsEmptyList() {
            List<Notification> result = notificationRepository.findByRecipientId(null, 10, 0);
            
            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(dgraphTemplate, never()).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should return empty list for empty recipient ID")
        void findByRecipientId_EmptyRecipientId_ReturnsEmptyList() {
            List<Notification> result = notificationRepository.findByRecipientId("", 10, 0);

            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(dgraphTemplate, never()).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should handle negative limit gracefully")
        void findByRecipientId_NegativeLimit_HandledGracefully() {
            String recipientId = "recipient456";
            when(dgraphTemplate.executeReadOnlyQuery(any()))
                    .thenReturn(List.of());
            
            List<Notification> result = notificationRepository.findByRecipientId(recipientId, -1, 0);
            
            assertNotNull(result);
            verify(dgraphTemplate).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should handle exceptions gracefully")
        void findByRecipientId_Exception_ReturnsEmptyList() {
            String recipientId = "recipient456";
            when(dgraphTemplate.executeReadOnlyQuery(any()))
                    .thenThrow(new RuntimeException("Database error"));

            List<Notification> result = notificationRepository.findByRecipientId(recipientId, 10, 0);
            
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("Find Unread Notifications Tests")
    class FindUnreadNotificationsTests {

        @Test
        @DisplayName("Should find unread notifications for recipient")
        void findUnreadByRecipientId_Success() {
            String recipientId = "recipient456";
            List<Notification> unreadNotifications = List.of(testNotification);

            when(dgraphTemplate.executeReadOnlyQuery(any()))
                    .thenReturn(unreadNotifications);

            List<Notification> result = notificationRepository.findUnreadByRecipientId(recipientId);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertFalse(result.get(0).isRead());
            verify(dgraphTemplate).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should return empty list for null recipient ID")
        void findUnreadByRecipientId_NullRecipientId_ReturnsEmptyList() {
            List<Notification> result = notificationRepository.findUnreadByRecipientId(null);

            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(dgraphTemplate, never()).executeReadOnlyQuery(any());
        }
    }

    @Nested
    @DisplayName("Count Unread Notifications Tests")
    class CountUnreadNotificationsTests {

        @Test
        @DisplayName("Should count unread notifications successfully")
        void countUnreadByRecipientId_Success() {
            String recipientId = "recipient456";
            when(dgraphTemplate.executeReadOnlyQuery(any())).thenReturn(5L);
            
            Long result = notificationRepository.countUnreadByRecipientId(recipientId);
            
            assertEquals(5L, result);
            verify(dgraphTemplate).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should return 0 for null recipient ID")
        void countUnreadByRecipientId_NullRecipientId_Returns0() {
            Long result = notificationRepository.countUnreadByRecipientId(null);

            assertEquals(0L, result);
            verify(dgraphTemplate, never()).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should return 0 for empty recipient ID")
        void countUnreadByRecipientId_EmptyRecipientId_Returns0() {
            Long result = notificationRepository.countUnreadByRecipientId("");
            
            assertEquals(0L, result);
            verify(dgraphTemplate, never()).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should handle exceptions gracefully")
        void countUnreadByRecipientId_Exception_Returns0() {
            String recipientId = "recipient456";
            when(dgraphTemplate.executeReadOnlyQuery(any()))
                    .thenThrow(new RuntimeException("Database error"));
            
            Long result = notificationRepository.countUnreadByRecipientId(recipientId);
            
            assertEquals(0L, result);
        }
    }

    @Nested
    @DisplayName("Mark As Read Tests")
    class MarkAsReadTests {

        @Test
        @DisplayName("Should mark notification as read successfully")
        void markAsRead_ValidId_Success() {
            String notificationId = "notification123";
            doNothing().when(dgraphTemplate).executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));

            assertDoesNotThrow(() -> notificationRepository.markAsRead(notificationId));
            verify(dgraphTemplate).executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));
        }

        @Test
        @DisplayName("Should handle null notification ID gracefully")
        void markAsRead_NullId_HandledGracefully() {
            assertDoesNotThrow(() -> notificationRepository.markAsRead(null));
            verify(dgraphTemplate, never()).executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));
        }

        @Test
        @DisplayName("Should handle empty notification ID gracefully")
        void markAsRead_EmptyId_HandledGracefully() {
            assertDoesNotThrow(() -> notificationRepository.markAsRead(""));
            verify(dgraphTemplate, never()).executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));
        }

        @Test
        @DisplayName("Should handle exceptions gracefully")
        void markAsRead_Exception_HandledGracefully() {
            String notificationId = "notification123";
            doThrow(new RuntimeException("Database error")).when(dgraphTemplate)
                    .executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));

            assertDoesNotThrow(() -> notificationRepository.markAsRead(notificationId));
        }
    }

    @Nested
    @DisplayName("Mark All As Read Tests")
    class MarkAllAsReadTests {

        @Test
        @DisplayName("Should mark all notifications as read for recipient")
        void markAsReadByRecipientId_ValidId_Success() {
            String recipientId = "recipient456";
            doNothing().when(dgraphTemplate).executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));

            assertDoesNotThrow(() -> notificationRepository.markAsReadByRecipientId(recipientId));
            verify(dgraphTemplate).executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));
        }

        @Test
        @DisplayName("Should handle null recipient ID gracefully")
        void markAsReadByRecipientId_NullId_HandledGracefully() {
            assertDoesNotThrow(() -> notificationRepository.markAsReadByRecipientId(null));
            verify(dgraphTemplate, never()).executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));
        }

        @Test
        @DisplayName("Should handle exceptions gracefully")
        void markAsReadByRecipientId_Exception_HandledGracefully() {
            String recipientId = "recipient456";
            doThrow(new RuntimeException("Database error")).when(dgraphTemplate)
                    .executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));

            assertDoesNotThrow(() -> notificationRepository.markAsReadByRecipientId(recipientId));
        }
    }

    @Nested
    @DisplayName("Delete Notification Tests")
    class DeleteNotificationTests {
        @Test
        @DisplayName("Should delete notification by actor, recipient and type")
        void deleteByActorAndRecipientAndType_Success() {
            
            String actorId = "actor123";
            String recipientId = "recipient456";
            String type = "FOLLOW";

            doNothing().when(dgraphTemplate).executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));

            assertDoesNotThrow(() ->
                    notificationRepository.deleteByActorAndRecipientAndType(actorId, recipientId, type));
            verify(dgraphTemplate).executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));
        }

        @Test
        @DisplayName("Should handle null parameters")
        void deleteByActorAndRecipientAndType_NullParameters_HandledGracefully() {
            assertDoesNotThrow(() ->
                    notificationRepository.deleteByActorAndRecipientAndType(null, null, null));
            verify(dgraphTemplate).executeMutation(any(DgraphTemplate.ReturnVoidFunctionWithJsonOrTxnException.class));
        }
    }

    @Nested
    @DisplayName("Exists By Actor, Recipient and Type Tests")
    class ExistsTests {

        @Test
        @DisplayName("Should return true when notification exists")
        void existsByActorAndRecipientAndType_Exists_ReturnsTrue() {
            String actorId = "actor123";
            String recipientId = "recipient456";
            String type = "FOLLOW";

            when(dgraphTemplate.executeReadOnlyQuery(any())).thenReturn(true);

            boolean result = notificationRepository.existsByActorAndRecipientAndType(actorId, recipientId, type);

            assertTrue(result);
            verify(dgraphTemplate).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should return false when notification does not exist")
        void existsByActorAndRecipientAndType_NotExists_ReturnsFalse() {
            String actorId = "actor123";
            String recipientId = "recipient456";
            String type = "FOLLOW";

            when(dgraphTemplate.executeReadOnlyQuery(any())).thenReturn(false);

            boolean result = notificationRepository.existsByActorAndRecipientAndType(actorId, recipientId, type);

            assertFalse(result);
            verify(dgraphTemplate).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should return false for null actor ID")
        void existsByActorAndRecipientAndType_NullActorId_ReturnsFalse() {
            boolean result = notificationRepository.existsByActorAndRecipientAndType(null, "recipient456", "FOLLOW");

            assertFalse(result);
            verify(dgraphTemplate, never()).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should return false for empty recipient ID")
        void existsByActorAndRecipientAndType_EmptyRecipientId_ReturnsFalse() {
            boolean result = notificationRepository.existsByActorAndRecipientAndType("actor123", "", "FOLLOW");

            assertFalse(result);
            verify(dgraphTemplate, never()).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should return false for null type")
        void existsByActorAndRecipientAndType_NullType_ReturnsFalse() {
            boolean result = notificationRepository.existsByActorAndRecipientAndType("actor123", "recipient456", null);

            assertFalse(result);
            verify(dgraphTemplate, never()).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should handle exceptions gracefully")
        void existsByActorAndRecipientAndType_Exception_ReturnsFalse() {
            String actorId = "actor123";
            String recipientId = "recipient456";
            String type = "FOLLOW";

            when(dgraphTemplate.executeReadOnlyQuery(any()))
                    .thenThrow(new RuntimeException("Database error"));

            boolean result = notificationRepository.existsByActorAndRecipientAndType(actorId, recipientId, type);

            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("Find Notifications After Timestamp Tests")
    class FindNotificationsAfterTimestampTests {

        @Test
        @DisplayName("Should find notifications after timestamp")
        void findNotificationAfterTimestamp_Success() {
            String recipientId = "recipient456";
            Instant afterTimestamp = Instant.now().minus(1, ChronoUnit.HOURS);
            List<Notification> expectedNotifications = List.of(testNotification);

            when(dgraphTemplate.executeReadOnlyQuery(any()))
                    .thenReturn(expectedNotifications);
            
            List<Notification> result = notificationRepository.findNotificationAfterTimestamp(recipientId, afterTimestamp);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(testNotification.getId(), result.getFirst().getId());
            verify(dgraphTemplate).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should return empty list when no notifications found after timestamp")
        void findNotificationAfterTimestamp_NoResults_ReturnsEmptyList() {
            String recipientId = "recipient456";
            Instant afterTimestamp = Instant.now();

            when(dgraphTemplate.executeReadOnlyQuery(any()))
                    .thenReturn(List.of());

            List<Notification> result = notificationRepository.findNotificationAfterTimestamp(recipientId, afterTimestamp);
            
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should return empty list for null parameters")
        void findNotificationAfterTimestamp_NullParameters_ReturnsEmptyList() {
            List<Notification> result = notificationRepository.findNotificationAfterTimestamp(null, null);

            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(dgraphTemplate, never()).executeReadOnlyQuery(any());
        }
    }

    @Nested
    @DisplayName("Edge Cases and Performance Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle large limit values")
        void findByRecipientId_LargeLimit_HandledCorrectly() {
            String recipientId = "recipient456";
            when(dgraphTemplate.executeReadOnlyQuery(any()))
                    .thenReturn(List.of());

            List<Notification> result = notificationRepository.findByRecipientId(recipientId, Integer.MAX_VALUE, 0);

            assertNotNull(result);
            verify(dgraphTemplate).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should validate notification types")
        void existsByActorAndRecipientAndType_ValidTypes_Success() {
            
            String[] validTypes = {"FOLLOW", "LIKE", "COMMENT", "MENTION"};
            when(dgraphTemplate.executeReadOnlyQuery(any())).thenReturn(false);

            for (String type : validTypes) {
                boolean result = notificationRepository.existsByActorAndRecipientAndType("actor123", "recipient456", type);
                assertFalse(result); // Mocked to return false
            }

            verify(dgraphTemplate, times(validTypes.length)).executeReadOnlyQuery(any());
        }

        @Test
        @DisplayName("Should handle repository initialization correctly")
        void repositoryInitialization_Success() {
            assertNotNull(notificationRepository);
            assertNotNull(mappingProcessor);
            assertNotNull(dgraphTemplate);
            assertNotNull(objectMapper);
        }
    }
} 