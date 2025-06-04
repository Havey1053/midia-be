package dev.huyhoangg.midia.domain.model.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.huyhoangg.midia.dgraph.annotation.DgraphNode;
import dev.huyhoangg.midia.dgraph.annotation.DgraphPredicate;
import dev.huyhoangg.midia.dgraph.annotation.Relationship;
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
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {
    @DgraphPredicate("id")
    private String id; // uuid
    @DgraphPredicate("user.user_name")
    private String userName;

    @DgraphPredicate("user.profile")
    @Relationship(eagerFetch = true)
    private UserProfile profile;

    @DgraphPredicate("user.credential")
    @Relationship
    private UserCredential credential;

    @DgraphPredicate("user.stats")
    @Relationship(eagerFetch = true)
    private UserStats stats;

    @DgraphPredicate("user.followings")
    @Relationship
    private Set<User> followings;

    @DgraphPredicate("user.followers")
    @Relationship
    private Set<User> followers;

    @DgraphPredicate("created_at")
    private Instant createdAt;

    @DgraphPredicate("updated_at")
    private Instant updatedAt;

    @DgraphPredicate("deleted_at")
    private Instant deletedAt;
}
