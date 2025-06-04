package dev.huyhoangg.midia.api.graphql.user;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import dev.huyhoangg.midia.business.user.UserCommonService;
import dev.huyhoangg.midia.codegen.types.User;
import dev.huyhoangg.midia.codegen.types.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;

import java.util.List;

@DgsComponent
@RequiredArgsConstructor
public class UserDatafetcher {
    private final UserCommonService userCommonService;

    @DgsQuery
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    public User me() {
        return null;
    }

    @DgsQuery
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    public UserProfile userProfile(@InputArgument String id) {
        return userCommonService.getUserProfile(id);
    }

    @DgsQuery
    @Secured("ROLE_ADMIN")
    public List<User> users() {
        return null;
    }
}
