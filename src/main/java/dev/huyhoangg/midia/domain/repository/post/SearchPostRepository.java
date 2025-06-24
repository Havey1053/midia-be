package dev.huyhoangg.midia.domain.repository.post;

import dev.huyhoangg.midia.domain.model.post.Post;

import java.util.Optional;

public interface SearchPostRepository {
    Optional<Post> findPostByCaptionContaining(String caption);
}
