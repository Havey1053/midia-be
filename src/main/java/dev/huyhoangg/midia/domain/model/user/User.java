package dev.huyhoangg.midia.domain.model.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.huyhoangg.midia.annotation.DgraphNode;
import dev.huyhoangg.midia.annotation.DgraphPredicate;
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
    private UserProfile profile;
    @DgraphPredicate("user.credential")
    private UserCredential credential;
    @DgraphPredicate("user.stats")
    private UserStats stats;

    @DgraphPredicate("user.followings")
    private Set<User> followings;
    @DgraphPredicate("user.followers")
    private Set<User> followers;

    @DgraphPredicate("created_at")
    private Instant createdAt;
    @DgraphPredicate("updated_at")
    private Instant updatedAt;
    @DgraphPredicate("deleted_at")
    private Instant deletedAt;
}
