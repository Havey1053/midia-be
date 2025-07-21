package dev.huyhoangg.midia.api.graphql.user;

import com.netflix.graphql.dgs.*;
import dev.huyhoangg.midia.business.user.UserCommonService;
import dev.huyhoangg.midia.codegen.types.SocialAccount;
import dev.huyhoangg.midia.codegen.types.User;
import dev.huyhoangg.midia.codegen.types.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@DgsComponent
@RequiredArgsConstructor
public class UserDatafetcher {
    private final UserCommonService userCommonService;

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public User me() {
        return userCommonService.getMyInfo();
    }

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public UserProfile userProfile(@InputArgument String userId) {
        return userCommonService.getUserProfile(userId);
    }

    @DgsQuery
    public User user(@InputArgument String userId) {
        return userCommonService.getUserById(userId);
    }

    @DgsQuery
    @PreAuthorize("hasRole('ADMIN')")
    public graphql.relay.Connection<User> users(@InputArgument Integer first, @InputArgument String after) {
        return userCommonService.getUsersConnection(first, after);
    }

    @DgsData(parentType = "User", field = "socialAccounts")
    @PreAuthorize("isAuthenticated()")
    public List<SocialAccount> socialAccounts(DgsDataFetchingEnvironment dfe) {
        User user = dfe.getSource();
        return userCommonService.getSocialAccountsByUserId(user.getId());
    }
}
