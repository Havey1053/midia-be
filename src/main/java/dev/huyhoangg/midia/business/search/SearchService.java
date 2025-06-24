package dev.huyhoangg.midia.business.search;

import dev.huyhoangg.midia.domain.model.post.Post;
import dev.huyhoangg.midia.domain.model.user.User;

import java.util.Optional;

public interface SearchService {
    Optional<User> searchUserByKeyword(String kw);

    Optional<Post> searchPostByKeyword(String kw);
}
