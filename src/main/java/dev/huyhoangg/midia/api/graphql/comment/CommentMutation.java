package dev.huyhoangg.midia.api.graphql.comment;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.InputArgument;

import dev.huyhoangg.midia.business.comment.CommentService;
import dev.huyhoangg.midia.codegen.types.Comment;
import dev.huyhoangg.midia.codegen.types.CommentInput;
import lombok.RequiredArgsConstructor;

@DgsComponent
@RequiredArgsConstructor
public class CommentMutation {

    private final CommentService commentService;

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
