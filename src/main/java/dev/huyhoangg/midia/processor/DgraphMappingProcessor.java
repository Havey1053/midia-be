package dev.huyhoangg.midia.processor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.huyhoangg.midia.annotation.DgraphNode;
import dev.huyhoangg.midia.annotation.DgraphPredicate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DgraphMappingProcessor {
    private final ObjectMapper objectMapper;

    public <T> String mapToDgraphNode(T entity) throws JsonProcessingException {
        Map<String, Object> fields = new HashMap<>();
        if (!entity.getClass().isAnnotationPresent(DgraphNode.class)) {
            throw new IllegalArgumentException("Invalid class");
        }
        for (var field : entity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            if (field.isAnnotationPresent(DgraphPredicate.class)) {
                try {
                    var value = field.get(entity);
                    if (value != null) {
                        fields.put(field.getAnnotation(DgraphPredicate.class).value(), value);
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        fields.put("dgraph.type", entity.getClass().getSimpleName());
        return objectMapper.writeValueAsString(fields);
    }

    public <T> T fromDgraphNode(String json, Class<T> clazz)
            throws JsonProcessingException, NoSuchMethodException,
            InvocationTargetException, InstantiationException, IllegalAccessException {
        var type = clazz.getSimpleName();
        var jsonNode = objectMapper.readTree(json);
        if (!type.equals(jsonNode.get("dgraph.type").asText())) {
            throw new IllegalArgumentException("Invalid type");
        }
        if (!clazz.isAnnotationPresent(DgraphNode.class)) {
            throw new IllegalArgumentException("Invalid class");
        }
        var instance = clazz.getConstructor().newInstance();
        for (var field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            if (field.isAnnotationPresent(DgraphPredicate.class)) {
                var fieldType = field.getType();
                var value = jsonNode.get(field.getAnnotation(DgraphPredicate.class).value());
                if (value != null) {
                    switch (fieldType.getSimpleName()) {
                        case "String" -> field.set(instance, value.asText());
                        case "Integer" -> field.set(instance, value.asInt());
                        case "Long" -> field.set(instance, value.asLong());
                        case "Boolean" -> field.set(instance, value.asBoolean());
                        case "Double" -> field.set(instance, value.asDouble());
                        case "Instant" -> field.set(instance, Instant.parse(value.asText()));
                    }
                }
            }
        }
        return instance;
    }
}
