package dev.huyhoangg.midia.business.comment;

import dev.huyhoangg.midia.codegen.types.Comment;
import dev.huyhoangg.midia.codegen.types.CommentInput;
import dev.huyhoangg.midia.codegen.types.PagedComments;

public interface CommentService {
    Comment createComment(CommentInput input);

    Boolean deleteComment(String commentId);

    Boolean likeComment(String commentId, String userId);

    Boolean unlikeComment(String commentId, String userId);

    Comment comment(String id);

    PagedComments commentsByPost(String postId, int offset, int limit);
}
