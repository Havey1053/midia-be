package dev.huyhoangg.midia.business.user;

import dev.huyhoangg.midia.codegen.types.RegisterUserInput;
import dev.huyhoangg.midia.codegen.types.RegisterUserResp;

public interface UserCommonService {
    RegisterUserResp registerUser(RegisterUserInput registerUserInput);
}
