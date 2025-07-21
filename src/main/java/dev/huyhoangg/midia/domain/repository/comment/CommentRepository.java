package dev.huyhoangg.midia.domain.repository.comment;

import dev.huyhoangg.midia.domain.model.comment.Comment;
import graphql.relay.Connection;
import org.springframework.lang.Nullable;

import java.util.Optional;

public interface CommentRepository {
        Comment save(Comment comment);

        Optional<Comment> findById(String id);

        Connection<Comment> findByPostIdOrderByCreatedAt(
                        String postId, @Nullable Integer first, @Nullable String after);

        Connection<Comment> findRepliesByParentIdOrderByCreatedAt(
                        String parentId, @Nullable Integer first, @Nullable String after);

        void deleteById(String id);
}