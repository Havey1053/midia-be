package dev.huyhoangg.midia.business.comment;

import dev.huyhoangg.midia.business.user.UserMapper;
import dev.huyhoangg.midia.business.user.UserNotExistsException;
import dev.huyhoangg.midia.codegen.types.Comment;
import dev.huyhoangg.midia.codegen.types.CommentConnection;
import dev.huyhoangg.midia.codegen.types.CommentEdge;
import dev.huyhoangg.midia.codegen.types.CommentInput;
import dev.huyhoangg.midia.codegen.types.CustomPageInfo;
import dev.huyhoangg.midia.domain.model.post.Post;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.repository.comment.CommentRepository;
import dev.huyhoangg.midia.domain.repository.post.PostRepository;
import dev.huyhoangg.midia.domain.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;
    private final UserMapper userMapper;

    @Override
    public Comment createComment(CommentInput input, String userId) {
        User author = userRepository
                .findById(userId)
                .orElseThrow(() -> new UserNotExistsException());
        Post post = postRepository
                .findById(input.getPostId())
                .orElseThrow(() -> new IllegalArgumentException("Post not found: " + input.getPostId()));

        dev.huyhoangg.midia.codegen.types.User gqlAuthor = userMapper.toGraphQLUserType(author);
        Comment comment = Comment.newBuilder()
                .id(UUID.randomUUID().toString())
                .content(input.getContent())
                .author(gqlAuthor)
                .createdAt(Instant.now().toString())
                .build();

        if (input.getParentId() != null) {
            Comment parent = commentMapper.toGraphQL(commentRepository
                    .findById(input.getParentId())
                    .orElseThrow(
                            () -> new IllegalArgumentException("Parent comment not found: " + input.getParentId())));
            comment.setParent(parent);
        }

        dev.huyhoangg.midia.domain.model.comment.Comment saved = commentRepository
                .save(commentMapper.toDomain(comment));
        post.getComments().add(commentMapper.toGraphQL(saved));
        postRepository.save(post);

        log.info("Created comment {} for post {} by {}", saved.getId(), post.getId(), author.getId());
        return commentMapper.toGraphQL(saved);
    }

    @Override
    public Boolean deleteComment(String commentId, String userId) {
        return commentRepository
                .findById(commentId)
                .filter(c -> c.getAuthor().getId().equals(userId))
                .map(c -> {
                    postRepository.findByCommentsId(commentId).ifPresent(post -> {
                        post.getComments().removeIf(com -> com.getId().equals(commentId));
                        postRepository.save(post);
                    });
                    commentRepository.deleteById(commentId);
                    log.info("Deleted comment {}", commentId);
                    return true;
                })
                .orElse(false);
    }

    @Override
    public Boolean likeComment(String commentId, String userId) {
        if (commentRepository.existsLike(commentId, userId))
            return false;
        commentRepository.addLike(commentId, userId);
        return true;
    }

    @Override
    public Boolean unlikeComment(String commentId, String userId) {
        if (!commentRepository.existsLike(commentId, userId))
            return false;
        commentRepository.removeLike(commentId, userId);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public Comment comment(String id) {
        return commentRepository
                .findById(id)
                .map(c -> commentMapper.toGraphQL(c))
                .orElse(null);
    }

    @Override
    public CommentConnection commentsByPost(String postId, int first, String after) {
        List<Comment> domainComments = commentMapper.toGraphQLList(commentRepository.findByPostId(postId, first, after));
        int total = commentRepository.countByPostId(postId);

        List<CommentEdge> edges = domainComments.stream()
                .map(c -> CommentEdge.newBuilder()
                        .node(c)
                        .cursor(c.getId())
                        .build())
                .collect(Collectors.toList());

        String endCursor = edges.isEmpty() ? null : edges.get(edges.size() - 1).getCursor();
        boolean hasNextPage = domainComments.size() == first; 

        CustomPageInfo pageInfo = CustomPageInfo.newBuilder()
                .endCursor(endCursor)
                .hasNextPage(hasNextPage)
                .build();

        return CommentConnection.newBuilder()
                .edges(edges)
                .pageInfo(pageInfo)
                .totalCount(total)
                .build();
    }
}
