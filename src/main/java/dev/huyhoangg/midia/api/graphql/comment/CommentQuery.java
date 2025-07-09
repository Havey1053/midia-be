package dev.huyhoangg.midia.api.graphql.comment;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;

import dev.huyhoangg.midia.business.comment.CommentService;
import dev.huyhoangg.midia.codegen.types.Comment;
import dev.huyhoangg.midia.codegen.types.PagedComments;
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
    public PagedComments commentsByPost(
            @InputArgument String postId, @InputArgument int offset, @InputArgument int limit) {
        return commentService.commentsByPost(postId, offset, limit);
    }
}
