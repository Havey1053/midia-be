package dev.huyhoangg.midia.domain.model.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.huyhoangg.midia.dgraph.annotation.DgraphNode;
import dev.huyhoangg.midia.dgraph.annotation.DgraphPredicate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@DgraphNode
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserCredential {
    @DgraphPredicate("user_credential.email")
    private String email;

    @DgraphPredicate("user_credential.password")
    private String password;
}
