package dev.huyhoangg.midia.business.auth;

import dev.huyhoangg.midia.codegen.types.LoginInput;
import dev.huyhoangg.midia.codegen.types.LoginResp;

public interface AuthService {

    LoginResp login(LoginInput input);
}
