package dev.huyhoangg.midia.api.graphql.comment;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;

import dev.huyhoangg.midia.business.comment.CommentService;
import dev.huyhoangg.midia.codegen.types.Comment;
import dev.huyhoangg.midia.codegen.types.CommentInput;
import dev.huyhoangg.midia.codegen.types.PagedComments;
import lombok.RequiredArgsConstructor;

@DgsComponent
@RequiredArgsConstructor
public class CommentDatafetcher {
    private final CommentService commentService;

    @DgsQuery
    public Comment comment(@InputArgument String id) {
        return commentService.comment(id);
    }

    @DgsQuery
    public PagedComments commentsByPost(
            @InputArgument String postId, @InputArgument int offset, @InputArgument int limit) {
        return commentService.commentsByPost(postId, offset, limit);
    }

    @DgsMutation
    public Comment createComment(@InputArgument CommentInput input) {
        return commentService.createComment(input);
    }

    @DgsMutation
    public Boolean deleteComment(@InputArgument String id) {
        return commentService.deleteComment(id);
    }

    @DgsMutation
    public Boolean likeComment(@InputArgument String commentId, @InputArgument String userId) {
        return commentService.likeComment(commentId, userId);
    }

    @DgsMutation
    public Boolean unlikeComment(@InputArgument String commentId, @InputArgument String userId) {
        return commentService.unlikeComment(commentId, userId);
    }
}
