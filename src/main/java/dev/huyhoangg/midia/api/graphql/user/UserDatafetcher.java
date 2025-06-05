package dev.huyhoangg.midia.api.graphql.user;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import dev.huyhoangg.midia.business.user.UserCommonService;
import dev.huyhoangg.midia.codegen.types.User;
import dev.huyhoangg.midia.codegen.types.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@DgsComponent
@RequiredArgsConstructor
public class UserDatafetcher {
    private final UserCommonService userCommonService;

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public User me() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @DgsQuery
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    public UserProfile userProfile(@InputArgument String id) {
        return userCommonService.getUserProfile(id);
    }

    @DgsQuery
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> users() {
        return null;
    }
}
