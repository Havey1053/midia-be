package dev.huyhoangg.midia.domain.repository.comment;

import dev.huyhoangg.midia.domain.model.comment.Comment;
import dev.huyhoangg.midia.domain.model.user.User;

import java.util.List;
import java.util.Optional;

public interface CommentRepository {
    Comment save(Comment attachment);

    Optional<Comment> findById(String id);

    List<Comment> findByPostId(String postId);

    void deleteById(String id);

    List<Comment> findByParentId(String parentCommentId);

    void deleteByParentId(String parentCommentId);

    List<Comment> findByPostId(String postId, int offset, int limit);

    int countByPostId(String postId);

    void addLike(String commentId, String userId);

    void removeLike(String commentId, String userId);

    long countLikes(String commentId);

    boolean existsLike(String commentId, String userId);

    List<Comment> findByUserId(String userId, int offset, int limit);

    List<User> findLikersByCommentId(String commentId);
}
