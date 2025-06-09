package dev.huyhoangg.midia.processor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.huyhoangg.midia.domain.model.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.lang.reflect.InvocationTargetException;
import java.time.Instant;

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
    void testMappingFromDgraphNodeSuccessful() throws JsonProcessingException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        var now = Instant.now();
        var testUser = "{ \"dgraph.type\": \"User\", \"id\": \"1\", \"user.user_name\": \"test_user\", \"created_at\": \"" + now + "\", \"updated_at\": \"" + now + "\" }";
        System.out.println("testUser: " + testUser);
        var expected = User.builder()
                .id("1")
                .userName("test_user")
                .createdAt(now)
                .updatedAt(now)
                .build();
        System.out.println("expected: " + expected);
        var actual = dgraphMappingProcessor.fromDgraphNode(testUser, User.class);

        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getUserName(), actual.getUserName());
        assertEquals(expected.getCreatedAt(), actual.getCreatedAt());
        assertEquals(expected.getUpdatedAt(), actual.getUpdatedAt());
    }
}
