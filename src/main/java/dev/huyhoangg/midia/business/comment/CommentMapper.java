package dev.huyhoangg.midia.business.comment;

import dev.huyhoangg.midia.business.user.UserMapper;
import dev.huyhoangg.midia.codegen.types.CommentConnection;
import dev.huyhoangg.midia.codegen.types.CommentEdge;
import dev.huyhoangg.midia.codegen.types.PageInfo;
import dev.huyhoangg.midia.domain.model.comment.Comment;
import graphql.relay.Connection;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;
import java.util.stream.Collectors;
@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {UserMapper.class}
)
public interface CommentMapper {
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "replies", ignore = true)
    dev.huyhoangg.midia.codegen.types.Comment toGraphQLComment(Comment comment);
    
    default CommentConnection toCommentConnection(Connection<Comment> connection) {
        List<CommentEdge> edges = connection.getEdges().stream()
                .map(edge -> CommentEdge.newBuilder()
                        .node(toGraphQLComment(edge.getNode()))
                        .cursor(edge.getCursor().getValue())
                        .build())
                .collect(Collectors.toList());

        PageInfo pageInfo = PageInfo.newBuilder()
                .startCursor(connection.getPageInfo().getStartCursor() != null ? 
                    connection.getPageInfo().getStartCursor().getValue() : null)
                .endCursor(connection.getPageInfo().getEndCursor() != null ? 
                    connection.getPageInfo().getEndCursor().getValue() : null)
                .hasPreviousPage(connection.getPageInfo().isHasPreviousPage())
                .hasNextPage(connection.getPageInfo().isHasNextPage())
                .build();

        return CommentConnection.newBuilder()
                .edges(edges)
                .pageInfo(pageInfo)
                .build();
    }
}