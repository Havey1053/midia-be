package dev.huyhoangg.midia.infrastructure.db.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.ByteString;
import dev.huyhoangg.midia.dgraph.processor.DgraphMappingProcessor;
import dev.huyhoangg.midia.dgraph.query.QueryBuilder;
import dev.huyhoangg.midia.dgraph.query.QueryParamType;
import dev.huyhoangg.midia.dgraph.query.QueryParams;
import dev.huyhoangg.midia.domain.model.post.Post;
import dev.huyhoangg.midia.domain.repository.post.PostRepository;
import io.dgraph.DgraphProto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Slf4j
public class DgraphPostRepository implements PostRepository {
    private final DgraphMappingProcessor mappingProcessor;
    private final DgraphTemplate dgraphTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public Post save(Post post) {
        return dgraphTemplate.executeMutation(txn -> {
            var jsonReq = mappingProcessor.toDgraphNode(post);
            log.info("Saving post: {}", jsonReq);
            var mutation = DgraphProto.Mutation.newBuilder()
                    .setSetJson(ByteString.copyFromUtf8(jsonReq))
                    .build();
            txn.mutate(mutation);
            txn.commit();
            return post;
        });
    }

    @Override
    public Optional<Post> findById(String id) {
        var query = QueryBuilder.builder()
                .queryName("find_post_by_id")
                .queryParams(new QueryParams("$id", QueryParamType.STRING))
                .forType(Post.class)
                .filterEquals("id", "$id")
                .limit(1)
                .build();

        return dgraphTemplate.executeReadOnlyQueryReturnOptional(txn -> {
            var vars = Collections.singletonMap("$id", id);
            var response = txn.queryWithVars(query, vars);
            var result = mappingProcessor.fromDefaultQueryResponse(response.getJson().toStringUtf8(), Post.class);
            return result.iterator().next();
        });
    }

    @Override
    public List<Post> findByAuthorId(String authorId, int limit, int offset) {
        String dgraphQuery = String.format("""
                query find_posts_by_author($authorId: string) {
                    q(func: type(Post), first: %d, offset: %d, orderdesc: created_at) @filter(eq(post.author, $authorId) AND eq(post.is_published, true)) {
                        uid
                        id
                        post.caption
                        post.image_urls
                        post.likes_count
                        post.comments_count
                        post.is_published
                        created_at
                        updated_at
                        post.author {
                            uid
                            id
                            user.user_name
                            user.profile {
                                user_profile.avatar_url
                                user_profile.full_name
                            }
                        }
                    }
                }
                """, limit, offset);

        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            var vars = Collections.singletonMap("$authorId", authorId);
            var response = txn.queryWithVars(dgraphQuery, vars);
            var result = mappingProcessor.fromDefaultQueryResponse(response.getJson().toStringUtf8(), Post.class);
            return new ArrayList<>(result);
        });
    }

    @Override
    public List<Post> findAllPublished(int limit, int offset) {
        String dgraphQuery = String.format("""
                query find_all_published_posts {
                    q(func: type(Post), first: %d, offset: %d, orderdesc: created_at) @filter(eq(post.is_published, true)) {
                        uid
                        id
                        post.caption
                        post.image_urls
                        post.likes_count
                        post.comments_count
                        post.is_published
                        created_at
                        updated_at
                        post.author {
                            uid
                            id
                            user.user_name
                            user.profile {
                                user_profile.avatar_url
                                user_profile.full_name
                            }
                        }
                    }
                }
                """, limit, offset);

        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            var response = txn.query(dgraphQuery);
            var result = mappingProcessor.fromDefaultQueryResponse(response.getJson().toStringUtf8(), Post.class);
            return new ArrayList<>(result);
        });
    }

    @Override
    public void delete(String id) {
        dgraphTemplate.executeMutation(txn -> {
            var query = String.format("""
                    query find_post_by_id {
                        post_uid as var(func: eq(id, "%s")) @filter(type(Post)) { uid }
                    }
                    """, id);
            var mutation = DgraphProto.Mutation.newBuilder()
                    .setDelNquads(ByteString.copyFromUtf8("uid(post_uid) * *"))
                    .setCond("@if(gt(len(post_uid), 0))")
                    .build();
            var request = DgraphProto.Request.newBuilder()
                    .setQuery(query)
                    .addMutations(mutation)
                    .setCommitNow(true)
                    .build();
            txn.doRequest(request);
            txn.commit();
        });
    }

    @Override
    public boolean existsById(String id) {
        var query = QueryBuilder.builder()
                .queryName("post_exists_by_id")
                .queryParams(new QueryParams("$id", QueryParamType.STRING))
                .forType(Post.class)
                .filterEquals("id", "$id")
                .fetchUidOnly(true)
                .limit(1)
                .build();
        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            var vars = Collections.singletonMap("$id", id);
            var response = txn.queryWithVars(query, vars);
            var jsonTree = objectMapper.readTree(response.getJson().toStringUtf8());
            var result = objectMapper.readValue(jsonTree.get("q").toString(),
                    new TypeReference<List<Map<String, Object>>>() {});
            return !result.isEmpty();
        });
    }

    @Override
    public Long countByAuthorId(String authorId) {
        String dgraphQuery = """
                query count_posts_by_author($authorId: string) {
                    q(func: type(Post)) @filter(eq(post.author, $authorId) AND eq(post.is_published, true)) {
                        count(uid)
                    }
                }
                """;

        return dgraphTemplate.executeReadOnlyQuery(txn -> {
            var vars = Collections.singletonMap("$authorId", authorId);
            var response = txn.queryWithVars(dgraphQuery, vars);
            var jsonTree = objectMapper.readTree(response.getJson().toStringUtf8());
            var resultArray = jsonTree.get("q");
            if (resultArray.isArray() && resultArray.size() > 0) {
                var countNode = resultArray.get(0).get("count");
                return countNode != null ? countNode.asLong() : 0L;
            }
            return 0L;
        });
    }

    @Override
    public void incrementLikesCount(String postId) {
        String dgraphQuery = String.format("""
                query find_post_by_id {
                    post as var(func: eq(id, "%s")) @filter(type(Post))
                }
                """, postId);

        dgraphTemplate.executeMutation(txn -> {
            var mutation = DgraphProto.Mutation.newBuilder()
                    .setSetNquads(ByteString.copyFromUtf8("uid(post) <post.likes_count> \"val(likes_count)\" ."))
                    .setCond("@if(gt(len(post), 0))")
                    .build();
            var request = DgraphProto.Request.newBuilder()
                    .setQuery(dgraphQuery)
                    .addMutations(mutation)
                    .setCommitNow(true)
                    .build();
            txn.doRequest(request);
            txn.commit();
        });
    }

    @Override
    public void decrementLikesCount(String postId) {
        String dgraphQuery = String.format("""
                query find_post_by_id {
                    post as var(func: eq(id, "%s")) @filter(type(Post)) {
                        likes_count as post.likes_count
                    }
                    decremented_count as math(likes_count - 1)
                }
                """, postId);

        dgraphTemplate.executeMutation(txn -> {
            var mutation = DgraphProto.Mutation.newBuilder()
                    .setSetNquads(ByteString.copyFromUtf8("uid(post) <post.likes_count> \"val(decremented_count)\" ."))
                    .setCond("@if(gt(len(post), 0))")
                    .build();
            var request = DgraphProto.Request.newBuilder()
                    .setQuery(dgraphQuery)
                    .addMutations(mutation)
                    .setCommitNow(true)
                    .build();
            txn.doRequest(request);
            txn.commit();
        });
    }

    @Override
    public void incrementCommentsCount(String postId) {
        String dgraphQuery = String.format("""
                query find_post_by_id {
                    post as var(func: eq(id, "%s")) @filter(type(Post)) {
                        comments_count as post.comments_count
                    }
                    incremented_count as math(comments_count + 1)
                }
                """, postId);

        dgraphTemplate.executeMutation(txn -> {
            var mutation = DgraphProto.Mutation.newBuilder()
                    .setSetNquads(ByteString.copyFromUtf8("uid(post) <post.comments_count> \"val(incremented_count)\" ."))
                    .setCond("@if(gt(len(post), 0))")
                    .build();
            var request = DgraphProto.Request.newBuilder()
                    .setQuery(dgraphQuery)
                    .addMutations(mutation)
                    .setCommitNow(true)
                    .build();
            txn.doRequest(request);
            txn.commit();
        });
    }

    @Override
    public void decrementCommentsCount(String postId) {
        String dgraphQuery = String.format("""
                query find_post_by_id {
                    post as var(func: eq(id, "%s")) @filter(type(Post)) {
                        comments_count as post.comments_count
                    }
                    decremented_count as math(comments_count - 1)
                }
                """, postId);

        dgraphTemplate.executeMutation(txn -> {
            var mutation = DgraphProto.Mutation.newBuilder()
                    .setSetNquads(ByteString.copyFromUtf8("uid(post) <post.comments_count> \"val(decremented_count)\" ."))
                    .setCond("@if(gt(len(post), 0))")
                    .build();
            var request = DgraphProto.Request.newBuilder()
                    .setQuery(dgraphQuery)
                    .addMutations(mutation)
                    .setCommitNow(true)
                    .build();
            txn.doRequest(request);
            txn.commit();
        });
    }
} 