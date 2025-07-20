package dev.huyhoangg.midia.api.graphql.user;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.InputArgument;

import dev.huyhoangg.midia.business.user.UserCommonService;
import dev.huyhoangg.midia.business.user.UserInteractionService;
import dev.huyhoangg.midia.codegen.types.EditUserInput;
import dev.huyhoangg.midia.codegen.types.RegisterUserInput;
import dev.huyhoangg.midia.codegen.types.RegisterUserResp;
import dev.huyhoangg.midia.codegen.types.UpdatePasswordResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;

@Slf4j
@DgsComponent
@RequiredArgsConstructor
public class UserMutation {
    private final UserCommonService userCommonService;
    private final UserInteractionService userInteractionService;
    private final RedisTemplate<String, String> redisTemplate;

    @DgsMutation
    public RegisterUserResp registerUser(@InputArgument RegisterUserInput input) {
        return userCommonService.registerUser(input);
    }

    @DgsMutation
    public UpdatePasswordResp updatePassword(@InputArgument("input") dev.huyhoangg.midia.codegen.types.UpdatePasswordInput input) {
        return userCommonService.updatePassword(input);
    }

    @DgsMutation
    @PreAuthorize("isAuthenticated()")
    public Boolean toggleFollow(@InputArgument String targetUserId) {
        var currentUser = userCommonService.getMyInfo();
        return userInteractionService.toggleFollow(currentUser.getId(), targetUserId);
    }
}
