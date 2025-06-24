package dev.huyhoangg.midia.domain.repository.user;

import dev.huyhoangg.midia.domain.model.user.User;

import java.util.List;
import java.util.Optional;

public interface SearchUserRepository {
    List<Optional<User>> findUserByUserNameContaining(String kw);

    List<Optional<User>> findUserByProfileFullNameContaining(String kw);
}
