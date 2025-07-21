package dev.huyhoangg.midia.infrastructure.db.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.ByteString;

import dev.huyhoangg.midia.dgraph.processor.DgraphMappingProcessor;
import dev.huyhoangg.midia.dgraph.query.QueryBuilder;
import dev.huyhoangg.midia.dgraph.query.QueryParamType;
import dev.huyhoangg.midia.dgraph.query.QueryParams;
import dev.huyhoangg.midia.domain.model.comment.Comment;
import dev.huyhoangg.midia.domain.repository.comment.CommentRepository;
import dev.huyhoangg.midia.infrastructure.util.ConnectionUtil;
import graphql.relay.Connection;
import graphql.relay.DefaultConnection;
import graphql.relay.DefaultConnectionCursor;
import graphql.relay.DefaultEdge;
import graphql.relay.DefaultPageInfo;
import graphql.relay.Edge;
import io.dgraph.DgraphProto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Slf4j
public class DgraphCommentRepository implements CommentRepository {
    private final DgraphMappingProcessor mappingProcessor;
    private final DgraphTemplate dgraphTemplate;
    private final ObjectMapper objectMapper;

    private static final Integer DEFAULT_UNLIMITED = 1000;

    private static final String FIND_COMMENTS_BY_POST_ID_ORDER_BY_CREATED_AT = """
            query find_comments_by_post_order_by_created_at($postId: string, $first: int = 1000, $after: string) {
                 q(func: type(Post)) @filter(eq(id, $postId)) {
                     comments : post.comments(orderdesc: created_at, first: $first)
                     @filter(lt(created_at, $after) AND eq(comment.parent, ""))
                     {
                         uid
                         expand(_all_)
                     }
                 }
            }
            """;

    private static final String FIND_REPLIES_BY_PARENT_ID_ORDER_BY_CREATED_AT = """
            query find_replies_by_parent_order_by_created_at($parentId: string, $first: int = 1000, $after: string) {
                 q(func: uid($parentId)) {
                     replies : comment.replies(orderdesc: created_at, first: $first)
                     @filter(lt(created_at, $after))
                     {
                         uid
                         expand(_all_)
                     }
                 }
            }
            """;

    @Override
    public Comment save(Comment comment) {
        var isUpdate = comment.getUid() != null && !comment.getUid().isBlank();
        if (!isUpdate) {
            comment.setUid("_:" + comment.getId());
        }
        return dgraphTemplate.executeMutation(txn -> {
            var jsonReq = mappingProcessor.toDgraphNode(comment);
            log.info("jsonReq: {}", jsonReq);

            var createComment = DgraphProto.Mutation.newBuilder()
                    .setSetJson(ByteString.copyFromUtf8(jsonReq))
                    .build();

            var mutations = new ArrayList<DgraphProto.Mutation>();
            mutations.add(createComment);

            // Create post-comment relationship
            if (comment.getPost() != null) {
                var createPostCommentRelationship = DgraphProto.Mutation.newBuilder()
                        .setSetJson(ByteString.copyFromUtf8(String.format("""
                                {
                                    "uid": "%s",
                                    "post.comments": [
                                        {
                                            "uid": "%s"
                                        }
                                    ]
                                }
                                """, comment.getPost().getUid(), comment.getUid())))
                        .build();
                mutations.add(createPostCommentRelationship);
            }

            // Create parent-reply relationship if this is a reply
            if (comment.getParent() != null) {
                var createParentReplyRelationship = DgraphProto.Mutation.newBuilder()
                        .setSetJson(ByteString.copyFromUtf8(String.format("""
                                {
                                    "uid": "%s",
                                    "comment.replies": [
                                        {
                                            "uid": "%s"
                                        }
                                    ]
                                }
                                """, comment.getParent().getUid(), comment.getUid())))
                        .build();
                mutations.add(createParentReplyRelationship);
            }

            var requestBuilder = DgraphProto.Request.newBuilder();
            for (int i = 0; i < mutations.size(); i++) {
                requestBuilder.addMutations(i, mutations.get(i));
            }
            var request = requestBuilder.setCommitNow(true).build();

            var response = txn.doRequest(request);
            if (!isUpdate) {
                var uid = response.getUidsMap().get(comment.getId());
                comment.setUid(uid);
            }
            return comment;
        });
    }

    public Optional<Comment> findById(String id) {
        var query = QueryBuilder.builder()
                .queryName("find_comment_by_id")
                .queryParams(new QueryParams("$id", QueryParamType.STRING))
                .forType(Comment.class)
                .filterEquals("id", "$id")
                .limit(1)
                .build();

        return dgraphTemplate.executeReadOnlyQueryReturnOptional(txn -> {
            var vars = Collections.singletonMap("$id", id);
            var response = txn.queryWithVars(query, vars);
            var result = mappingProcessor.fromDefaultQueryResponse(
                    response.getJson().toStringUtf8(), Comment.class);
            return result.iterator().next();
        });
    }

    @Override
    public Connection<Comment> findByPostIdOrderByCreatedAt(
            String postId, Integer first, String after) {
        var query = FIND_COMMENTS_BY_POST_ID_ORDER_BY_CREATED_AT;

        var isAfter = after != null && !after.isBlank();
        if (!isAfter) {
            query = query.replace("@filter(lt(created_at, $after) AND eq(comment.parent, \"\"))",
                    "@filter(eq(comment.parent, \"\"))");
        }

        var finalQuery = query;
        var finalFirst = first == null ? DEFAULT_UNLIMITED + 1 : first + 1;

        return (Connection<Comment>) dgraphTemplate.executeReadOnlyQuery(txn -> {
            var vars = new HashMap<String, String>();
            vars.put("$postId", postId);
            vars.put("$first", String.valueOf(finalFirst));
            if (isAfter) {
                vars.put("$after", ConnectionUtil.getValueFromConnectionCursor(new DefaultConnectionCursor(after)));
            }
            log.info("query: {}", finalQuery);

            var response = txn.queryWithVars(finalQuery, vars);
            var json = objectMapper.readTree(response.getJson().toStringUtf8());
            var commentsPayload = json.get("q").get(0).get("comments");
            var comments = objectMapper.readValue(commentsPayload.toString(),
                    new TypeReference<List<Comment>>() {
                    });

            log.info("comments: {}", comments);
            List<Edge<Comment>> edges = comments.stream()
                    .map(comment -> {
                        var cursor = ConnectionUtil.connectionCursor(comment.getUid());
                        return new DefaultEdge<>(comment, cursor);
                    })
                    .collect(Collectors.toList());

            if (edges.size() > first) {
                edges.removeLast();
            }

            var pageInfo = new DefaultPageInfo(
                    edges.isEmpty() ? null : edges.getFirst().getCursor(),
                    edges.isEmpty() ? null : edges.getLast().getCursor(),
                    isAfter,
                    comments.size() > (first == null ? DEFAULT_UNLIMITED : first));

            return new DefaultConnection<>(edges, pageInfo);
        });
    }

    @Override
    public Connection<Comment> findRepliesByParentIdOrderByCreatedAt(
            String parentId, Integer first, String after) {
        var query = FIND_REPLIES_BY_PARENT_ID_ORDER_BY_CREATED_AT;

        var isAfter = after != null && !after.isBlank();
        if (!isAfter) {
            query = query.replace("@filter(lt(created_at, $after))", "");
        }

        var finalQuery = query;
        var finalFirst = first == null ? DEFAULT_UNLIMITED + 1 : first + 1;

        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            var vars = new HashMap<String, String>();
            vars.put("$parentId", parentId);
            vars.put("$first", String.valueOf(finalFirst));
            if (isAfter) {
                vars.put("$after", ConnectionUtil.getValueFromConnectionCursor(new DefaultConnectionCursor(after)));
            }

            var response = txn.queryWithVars(finalQuery, vars);
            var json = objectMapper.readTree(response.getJson().toStringUtf8());
            var repliesPayload = json.get("q").get(0).get("replies");
            var replies = objectMapper.readValue(repliesPayload.toString(),
                    new TypeReference<List<Comment>>() {
                    });

            List<Edge<Comment>> edges = replies.stream()
                    .map(reply -> {
                        var cursor = ConnectionUtil.connectionCursor(reply.getUid());
                        return new DefaultEdge<>(reply, cursor);
                    })
                    .collect(Collectors.toList());

            if (edges.size() > first) {
                edges.removeLast();
            }

            var pageInfo = new DefaultPageInfo(
                    edges.isEmpty() ? null : edges.getFirst().getCursor(),
                    edges.isEmpty() ? null : edges.getLast().getCursor(),
                    isAfter,
                    replies.size() > (first == null ? DEFAULT_UNLIMITED : first));

            return new DefaultConnection<>(edges, pageInfo);
        });
    }

    @Override
    public void deleteById(String id) {
        Comment comment = findById(id).orElseThrow(() -> new RuntimeException("Comment not found"));
        comment.setDeletedAt(Instant.now());
        save(comment);
    }
}