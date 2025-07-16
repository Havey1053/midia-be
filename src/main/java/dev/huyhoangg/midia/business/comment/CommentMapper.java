package dev.huyhoangg.midia.business.comment;

import dev.huyhoangg.midia.domain.model.comment.Comment;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CommentMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "content", source = "content")
    @Mapping(target = "author", source = "author")
    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToString")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToString")
    @Mapping(target = "deletedAt", source = "deletedAt", qualifiedByName = "instantToString")
    @Mapping(target = "_parent", source = "parent")
    @Mapping(target = "replies")
    @Mapping(target = "likedBy")
    dev.huyhoangg.midia.codegen.types.Comment toGraphQL(Comment comment);

    List<dev.huyhoangg.midia.codegen.types.Comment> toGraphQLList(List<Comment> comments);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "content", source = "content")
    @Mapping(target = "author", source = "author")
    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "stringToInstant")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "stringToInstant")
    @Mapping(target = "deletedAt", source = "deletedAt", qualifiedByName = "stringToInstant")
    @Mapping(target = "parent", source = "parent")
    @Mapping(target = "replies")
    @Mapping(target = "likedBy")
    Comment toDomain(dev.huyhoangg.midia.codegen.types.Comment comment);

    @Named("instantToString")
    default String instantToString(Instant instant) {
        return instant == null ? null : instant.toString();
    }

    @Named("stringToInstant")
    default Instant stringToInstant(String ts) {
        if (ts == null) return null;
        try {
            return Instant.parse(ts);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
