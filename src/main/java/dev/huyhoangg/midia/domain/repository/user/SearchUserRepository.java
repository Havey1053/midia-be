package dev.huyhoangg.midia.domain.repository.user;

import dev.huyhoangg.midia.domain.model.user.User;

import java.util.Optional;

public interface SearchUserRepository {
    Optional<User> findUserByUserNameContaining(String kw);

    Optional<? extends User> findUserByProfileFullNameContaining(String kw);
}
