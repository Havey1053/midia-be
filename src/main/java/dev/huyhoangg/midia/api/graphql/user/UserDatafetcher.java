package dev.huyhoangg.midia.api.graphql.user;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.model.user.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;

import java.util.List;

@DgsComponent
@RequiredArgsConstructor
public class UserDatafetcher {

    @DgsQuery
    public User me() {
        return User.builder().build();
    }

    @DgsQuery
    public UserProfile userProfile(@InputArgument String id) {
        return null;
    }

    @DgsQuery
    @Secured("ROLE_ADMIN")
    public List<User> users() {
        return null;
    }
}
