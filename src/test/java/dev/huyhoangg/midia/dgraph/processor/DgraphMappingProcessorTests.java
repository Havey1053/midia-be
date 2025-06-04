package dev.huyhoangg.midia.dgraph.processor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.huyhoangg.midia.dgraph.processor.DgraphMappingProcessor;
import dev.huyhoangg.midia.domain.model.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class DgraphMappingProcessorTests {
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    DgraphMappingProcessor dgraphMappingProcessor;

    @Test
    void contextLoads() {
        assertNotNull(objectMapper);
        assertNotNull(dgraphMappingProcessor);
    }

    @Test
    void testMappingFromDgraphNode_Successful() throws JsonProcessingException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        var now = Instant.now();
        var testUser = "{ \"dgraph.type\": [\"User\"], \"id\": \"1\", \"user.user_name\": \"test_user\", \"created_at\": \"" + now + "\", \"updated_at\": \"" + now + "\" }";
        var expected = User.builder()
                .id("1")
                .userName("test_user")
                .createdAt(now)
                .updatedAt(now)
                .build();
        var actual = dgraphMappingProcessor.fromDgraphNode(testUser, User.class);

        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getUserName(), actual.getUserName());
        assertEquals(expected.getCreatedAt(), actual.getCreatedAt());
        assertEquals(expected.getUpdatedAt(), actual.getUpdatedAt());
    }

    @Test
    void testMappingRelationshipDgraphNode_Successful() throws JsonProcessingException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        var testUser = "{" +
                "\"dgraph.type\": [\"User\"], " +
                "\"id\": \"1\", " +
                "\"user.user_name\": \"test_user\", " +
                "\"user.followings\": [" +
                "{\"dgraph.type\": [\"User\"], \"id\": \"2\", \"user.user_name\": \"test_user_2\"}, " +
                "{\"dgraph.type\": [\"User\"], \"id\": \"3\", \"user.user_name\": \"test_user_3\"}" +
                "]" +
                "}";
        var expected = User.builder()
                .id("1")
                .userName("test_user")
                .followings(Set.of(
                        User.builder().id("2").userName("test_user_2").build(),
                        User.builder().id("3").userName("test_user_3").build()
                ))
                .build();
        var actual = dgraphMappingProcessor.fromDgraphNode(testUser, User.class);
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getUserName(), actual.getUserName());
        assertEquals(expected.getFollowings().stream().map(User::getId).collect(Collectors.toSet()),
                actual.getFollowings().stream().map(User::getId).collect(Collectors.toSet()));
    }
}
