package dev.huyhoangg.midia.api.graphql.comment;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import dev.huyhoangg.midia.business.comment.CommentMapper;
import dev.huyhoangg.midia.business.comment.CommentService;
import dev.huyhoangg.midia.codegen.types.CommentConnection;
import dev.huyhoangg.midia.codegen.types.Post;
import lombok.RequiredArgsConstructor;

@DgsComponent
@RequiredArgsConstructor
public class CommentQuery {
    private final CommentService commentService;
    private final CommentMapper commentMapper;

    @DgsData(parentType = "Post", field = "comments")
    public CommentConnection comments(DgsDataFetchingEnvironment dfe) {
        Post post = dfe.getSource();
        Integer first = dfe.getArgument("first");
        String after = dfe.getArgument("after");

        var connection = commentService.getCommentsByPostId(post.getId(), first, after);
        return commentMapper.toCommentConnection(connection);
    }
}