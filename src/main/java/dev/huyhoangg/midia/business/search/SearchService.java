package dev.huyhoangg.midia.business.search;

import dev.huyhoangg.midia.domain.model.user.User;

import java.util.List;
import java.util.Optional;

public interface SearchService {
    List<Optional<User>> searchUserByKeyword(String kw);
}
