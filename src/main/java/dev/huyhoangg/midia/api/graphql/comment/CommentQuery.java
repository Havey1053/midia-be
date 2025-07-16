package dev.huyhoangg.midia.api.graphql.comment;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;

import dev.huyhoangg.midia.business.comment.CommentService;
import dev.huyhoangg.midia.codegen.types.Comment;
import dev.huyhoangg.midia.codegen.types.CommentConnection;
import lombok.RequiredArgsConstructor;

@DgsComponent
@RequiredArgsConstructor
public class CommentQuery {
    private final CommentService commentService;

    @DgsQuery
    public Comment comment(@InputArgument String id) {
        return commentService.comment(id);
    }


    @DgsQuery
    public CommentConnection commentsByPost(
            @InputArgument String postId, @InputArgument int first, @InputArgument String after) {
        return commentService.commentsByPost(postId, first, after);
    }
}
