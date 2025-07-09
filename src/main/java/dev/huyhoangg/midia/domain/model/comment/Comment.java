package dev.huyhoangg.midia.domain.model.comment;

import com.google.auto.value.AutoValue.Builder;

import dev.huyhoangg.midia.codegen.types.User;
import dev.huyhoangg.midia.dgraph.annotation.DgraphNode;
import dev.huyhoangg.midia.dgraph.annotation.DgraphPredicate;
import dev.huyhoangg.midia.dgraph.annotation.Relationship;
import dev.huyhoangg.midia.domain.model.DgraphBaseModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@DgraphNode
public class Comment extends DgraphBaseModel {
    @DgraphPredicate("id")
    private String id;

    @DgraphPredicate("comment.content")
    private String content;

    @DgraphPredicate("comment.author")
    @Relationship(eagerFetch = true)
    private User author;

    @DgraphPredicate("created_at")
    private Instant createdAt;

    @DgraphPredicate("deleted_at")
    private Instant deletedAt;

    @DgraphPredicate("updated_at")
    private Instant updatedAt;

    @DgraphPredicate("comment.parent")
    @Relationship
    private Comment parent;

    @DgraphPredicate("comment.replies")
    @Relationship
    private Set<Comment> replies;

    @DgraphPredicate("comment.likedBy")
    @Relationship
    private Set<User> likedBy;
}
