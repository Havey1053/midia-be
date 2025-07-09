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
        String userId = input.getUserId();
        String resetToken = input.getResetToken();
        String newPassword = input.getNewPassword();
        String redisKey = "reset-password:" + userId;
        String tokenInRedis = redisTemplate.opsForValue().get(redisKey);
        if (tokenInRedis == null || !tokenInRedis.equals(resetToken)) {
            return new UpdatePasswordResp(false, "Invalid or expired reset token");
        }
        // Xoá token sau khi dùng
        redisTemplate.delete(redisKey);
        return userCommonService.updatePassword(input);
    }
}
