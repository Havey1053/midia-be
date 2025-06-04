package dev.huyhoangg.midia.dgraph.processor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.huyhoangg.midia.dgraph.annotation.DgraphNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class DgraphMappingProcessor {
    private final ObjectMapper objectMapper;

    public <T> String toDgraphNode(T entity) throws JsonProcessingException {
        if (!entity.getClass().isAnnotationPresent(DgraphNode.class)) {
            throw new IllegalArgumentException("Class is not annotated with @DgraphNode");
        }
        var fields = objectMapper.convertValue(entity, new TypeReference<Map<String, Object>>() {
        });
        fields.put("dgraph.type", entity.getClass().getSimpleName());
        return objectMapper.writeValueAsString(fields);
    }

    public <T> T fromDgraphNode(String json, Class<T> clazz) throws JsonProcessingException {
        var type = clazz.getSimpleName();
        var jsonNode = objectMapper.readTree(json);
        var dgraphType = jsonNode.get("dgraph.type").isArray() ? jsonNode.get("dgraph.type").get(0).asText() : null;
        if (!type.equals(dgraphType)) {
            throw new IllegalArgumentException("Class is not register as a Dgraph Type. Expected: " + type + ", Actual: " + dgraphType);
        }
        if (!clazz.isAnnotationPresent(DgraphNode.class)) {
            throw new IllegalArgumentException("Class is not annotated with @DgraphNode");
        }
        return objectMapper.readValue(json, clazz);
    }

    private <T> T fromDgraphRelationship(JsonNode jsonNode, Class<T> clazz) {
//        if (!clazz.isAnnotationPresent(DgraphNode.class)) {
//           throw new IllegalArgumentException("Class is not annotated with @DgraphNode");
//        }
        return null;
    }
}
