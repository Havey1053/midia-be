package dev.huyhoangg.midia.business.comment;

import dev.huyhoangg.midia.codegen.types.Comment;
import dev.huyhoangg.midia.codegen.types.CommentConnection;
import dev.huyhoangg.midia.codegen.types.CommentInput;

public interface CommentService {
    Comment createComment(CommentInput input, String userId);

    Boolean deleteComment(String commentId, String userId);

    Boolean likeComment(String commentId, String userId);

    Boolean unlikeComment(String commentId, String userId);

    Comment comment(String id);

    CommentConnection commentsByPost(String postId, int first, String after);
}