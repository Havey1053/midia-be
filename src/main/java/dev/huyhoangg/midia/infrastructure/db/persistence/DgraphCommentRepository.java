package dev.huyhoangg.midia.infrastructure.db.persistence;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.ByteString;

import dev.huyhoangg.midia.dgraph.processor.DgraphMappingProcessor;
import dev.huyhoangg.midia.dgraph.query.QueryBuilder;
import dev.huyhoangg.midia.dgraph.query.QueryParamType;
import dev.huyhoangg.midia.dgraph.query.QueryParams;
import dev.huyhoangg.midia.domain.model.comment.Comment;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.repository.comment.CommentRepository;
import io.dgraph.DgraphProto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.*;

@Repository
@RequiredArgsConstructor
@Slf4j
public class DgraphCommentRepository implements CommentRepository {
    private final DgraphMappingProcessor mappingProcessor;
    private final DgraphTemplate dgraphTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public Comment save(Comment comment) {
        return dgraphTemplate.executeMutation(txn -> {
            boolean isUpdate = comment.getUid() != null;
            if (!isUpdate) {
                comment.setUid("_:" + comment.getId());
                comment.setCreatedAt(Instant.now());
            } else {
                comment.setUpdatedAt(Instant.now());
            }
            String json = mappingProcessor.toDgraphNode(comment);
            DgraphProto.Mutation mu = DgraphProto.Mutation.newBuilder()
                    .setSetJson(ByteString.copyFromUtf8(json))
                    .build();
            var resp = txn.mutate(mu);
            txn.commit();
            String uid = isUpdate ? comment.getUid() : resp.getUidsMap().get(comment.getId());
            return findByUid(uid).orElseThrow();
        });
    }

    public Optional<Comment> findByUid(String uid) {
        String q = QueryBuilder.builder()
                .queryName("find_comment_by_uid")
                .withUids(uid)
                .forType(Comment.class)
                .build();
        return dgraphTemplate.executeReadOnlyQueryReturnOptional(txn -> {
            var resp = txn.query(q);
            var list = mappingProcessor.fromDefaultQueryResponse(
                    resp.getJson().toStringUtf8(), Comment.class);
            return list.isEmpty() ? null : list.iterator().next();
        });
    }

    @Override
    public Optional<Comment> findById(String id) {
        String q = QueryBuilder.builder()
                .queryName("find_comment_by_id")
                .queryParams(new QueryParams("$id", QueryParamType.STRING))
                .forType(Comment.class)
                .filterEquals("comment.id", "$id")
                .limit(1)
                .build();
        return dgraphTemplate.executeReadOnlyQueryReturnOptional(txn -> {
            var vars = Map.of("$id", id);
            var resp = txn.queryWithVars(q, vars);
            var rs = mappingProcessor.fromDefaultQueryResponse(resp.getJson().toStringUtf8(), Comment.class);
            return rs.iterator().next();
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Comment> findByParentId(String parentId) {
        var query = QueryBuilder.builder()
                .queryName("find_comments_by_parent")
                .queryParams(new QueryParams("$parentId", QueryParamType.STRING))
                .forType(Comment.class)
                .filterEquals("comment.parent", "$parentId")
                .build();
        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            var vars = Map.of("$parentId", parentId);
            var resp = txn.queryWithVars(query, vars);
            var rs = mappingProcessor.fromDefaultQueryResponse(resp.getJson().toStringUtf8(), Comment.class);
            return (List<Comment>) rs;
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Comment> findByPostId(String postId, int first, String after) {
        String query;
        if (after != null) {
            query = QueryBuilder.builder()
                    .queryName("find_comments_by_post")
                    .queryParams(new QueryParams("$postId", QueryParamType.STRING),
                            new QueryParams("$first", QueryParamType.INT),
                            new QueryParams("$after", QueryParamType.STRING))
                    .forType(Comment.class)
                    .filterEquals("comment.postId", "$postId")
                    .orderBy("createdAt", false)
                    .first("$first")
                    .after("$after")
                    .build();
        } else {
            query = QueryBuilder.builder()
                    .queryName("find_comments_by_post")
                    .queryParams(new QueryParams("$postId", QueryParamType.STRING),
                            new QueryParams("$first", QueryParamType.INT))
                    .forType(Comment.class)
                    .filterEquals("comment.postId", "$postId")
                    .orderBy("createdAt", false)
                    .first("$first")
                    .build();
        }
        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            Map<String, String> vars = new HashMap<>();
            vars.put("$postId", postId);
            vars.put("$first", String.valueOf(first));
            if (after != null) {
                vars.put("$after", after);
            }
            var resp = txn.queryWithVars(query, vars);
            var rs = mappingProcessor.fromDefaultQueryResponse(resp.getJson().toStringUtf8(), Comment.class);
            return (List<Comment>) rs;
        });
    }

    @Override
    public void deleteById(String id) {
        dgraphTemplate.executeMutation(txn -> {
            String delJson = String.format("{ \"uid\": \"%s\" }", id);
            DgraphProto.Mutation mu = DgraphProto.Mutation.newBuilder()
                    .setDeleteJson(ByteString.copyFromUtf8(delJson))
                    .build();
            txn.mutate(mu);
            txn.commit();
            return null;
        });
    }

    @Override
    public void deleteByParentId(String parentCommentId) {
        List<Comment> replies = findByParentId(parentCommentId);
        replies.forEach(c -> deleteById(c.getUid()));
    }

    @Override
    public int countByPostId(String postId) {
        String gql = """
                query count_comments_by_post($postId: string) {
                  countComments(func: eq(comment.postId, $postId)) {
                    count(uid)
                  }
                }
                """;

        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            Map<String, String> vars = Map.of("$postId", postId);
            var resp = txn.queryWithVars(gql, vars);
            JsonNode root = new ObjectMapper().readTree(resp.getJson().toStringUtf8());
            return root.path("countComments").get(0).path("count").asInt();
        });
    }

    @Override
    public void addLike(String commentId, String userId) {
        String json = String.format("{ \"uid\": \"%s\", \"comment.likedBy\": [{ \"uid\": \"%s\" }] }", commentId,
                userId);
        dgraphTemplate.executeMutation(txn -> {
            var mu = DgraphProto.Mutation.newBuilder()
                    .setSetJson(ByteString.copyFromUtf8(json))
                    .build();
            txn.mutate(mu);
            txn.commit();
        });
    }

    @Override
    public void removeLike(String commentId, String userId) {
        String json = String.format("{ \"uid\": \"%s\", \"comment.likedBy\": [{ \"uid\": \"%s\" }] }", commentId,
                userId);
        dgraphTemplate.executeMutation(txn -> {
            var mu = DgraphProto.Mutation.newBuilder()
                    .setDeleteJson(ByteString.copyFromUtf8(json))
                    .build();
            txn.mutate(mu);
            txn.commit();
        });
    }

    @Override
    public long countLikes(String commentId) {
        String q = String.format("{ q(func: uid(%s)) { count(comment.likedBy) } }", commentId);
        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            var resp = txn.query(q);
            var json = objectMapper.readTree(resp.getJson().toStringUtf8());
            return json.get("q").get(0).get("count").asLong();
        });
    }

    @Override
    public boolean existsLike(String commentId, String userId) {
        String q = String.format("{ q(func: uid(%s)) @filter(uid_in(comment.likedBy, %s)) { uid } }", commentId,
                userId);
        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            var resp = txn.query(q);
            var list = mappingProcessor.fromDefaultQueryResponse(resp.getJson().toStringUtf8(), Comment.class);
            return !list.isEmpty();
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Comment> findByUserId(String userId, int offset, int limit) {
        String q = QueryBuilder.builder()
                .queryName("find_comments_by_user")
                .queryParams(new QueryParams("$userId", QueryParamType.STRING))
                .forType(Comment.class)
                .filterEquals("comment.authorId", "$userId")
                .orderBy("created_at", true)
                .offset(offset)
                .limit(limit)
                .build();
        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            Map<String, String> vars = Map.of(
                    "$userId", userId,
                    "$offset", String.valueOf(offset),
                    "$limit", String.valueOf(limit));
            var resp = txn.queryWithVars(q, vars);
            var rs = mappingProcessor.fromDefaultQueryResponse(resp.getJson().toStringUtf8(), Comment.class);
            return (List<Comment>) rs;
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<User> findLikersByCommentId(String commentId) {
        String q = String.format("{ q(func: uid(%s)) { comment.likedBy { expand(User) } } }", commentId);
        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            var resp = txn.query(q);
            var list = mappingProcessor.fromDefaultQueryResponse(resp.getJson().toStringUtf8(), User.class);
            return (List<User>) list;
        });
    }
}
