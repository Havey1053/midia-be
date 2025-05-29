package dev.huyhoangg.midia.domain.model.user;

import dev.huyhoangg.midia.annotation.DgraphNode;
import dev.huyhoangg.midia.annotation.DgraphPredicate;
import dev.huyhoangg.midia.annotation.Relationship;
import lombok.*;

import java.time.Instant;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
@DgraphNode
public class User {
    @DgraphPredicate("id")
    private String id; // uuid
    @DgraphPredicate("user.user_name")
    private String userName;

    @Relationship("HAVE")
    private UserProfile profile;
    @Relationship("HAVE")
    private UserCredential credential;
    @Relationship("HAVE")
    private UserStats stats;

    @Relationship(value = "FOLLOWING", bidirectional = true)
    private Set<User> followings;
    @Relationship(value = "FOLLOWED", bidirectional = true)
    private Set<User> followers;

    @DgraphPredicate("created_at")
    private Instant createdAt;
    @DgraphPredicate("updated_at")
    private Instant updatedAt;
    @DgraphPredicate("deleted_at")
    private Instant deletedAt;

}
