package dev.huyhoangg.midia.api.graphql.user;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.InputArgument;

import dev.huyhoangg.midia.business.user.UserCommonService;
import dev.huyhoangg.midia.codegen.types.RegisterUserInput;
import dev.huyhoangg.midia.codegen.types.RegisterUserResp;
import dev.huyhoangg.midia.codegen.types.UpdatePasswordResp;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;

@DgsComponent
@RequiredArgsConstructor
public class UserMutation {
    private final UserCommonService userCommonService;
    private final RedisTemplate<String, String> redisTemplate;

    @DgsMutation
    public RegisterUserResp registerUser(@InputArgument RegisterUserInput input) {
        return userCommonService.registerUser(input);
    }

    @DgsMutation
    public UpdatePasswordResp updatePassword(@InputArgument("input") dev.huyhoangg.midia.codegen.types.UpdatePasswordInput input) {
        return userCommonService.updatePassword(input);
    }
}
