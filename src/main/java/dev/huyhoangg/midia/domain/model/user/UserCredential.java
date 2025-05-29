package dev.huyhoangg.midia.domain.model.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserCredential {
    private String email;
    private String password;
}
