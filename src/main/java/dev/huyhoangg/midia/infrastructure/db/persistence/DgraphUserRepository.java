package dev.huyhoangg.midia.infrastructure.db.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.protobuf.ByteString;
import dev.huyhoangg.midia.dgraph.processor.DgraphMappingProcessor;
import dev.huyhoangg.midia.dgraph.query.QueryBuilder;
import dev.huyhoangg.midia.dgraph.query.QueryParamType;
import dev.huyhoangg.midia.dgraph.query.QueryParams;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.model.user.UserCredential;
import dev.huyhoangg.midia.domain.repository.user.UserRepository;
import io.dgraph.DgraphClient;
import io.dgraph.DgraphProto;
import io.dgraph.TxnException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DgraphUserRepository implements UserRepository {
    private final DgraphClient dgraphClient;
    private final DgraphMappingProcessor mappingProcessor;

    @Override
    public boolean existsByEmail(String email) {
        return false;
    }

    @Override
    public boolean existsByUsername(String username) {
        return false;
    }

    @Override
    public Optional<User> findById(String id) {
        var query = """
                    query find_user_by_id($id: string) {
                        users(func: type(User)) @filter(eq(id, $id)) {
                            id
                            uid
                            user.user_name
                            dgraph.type
                        }
                    }
                """;
        try (var txn = dgraphClient.newReadOnlyTransaction()) {
            var vars = Collections.singletonMap("$id", id);
            var response = txn.queryWithVars(query, vars);
            var user = mappingProcessor.fromDgraphNode(response.getJson().toStringUtf8(), User.class);
            return Optional.of(user);
        } catch (JsonProcessingException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        var query = QueryBuilder.builder()
                .queryName("find_user_by_email")
                .queryParams(new QueryParams("email", QueryParamType.STRING))
                .forType(User.class)
                .filterEquals("user.email", "$email")
                .limit(1)
                .build();
        try (var txn = dgraphClient.newReadOnlyTransaction()) {
            var vars = Collections.singletonMap("$email", email);
            var response = txn.queryWithVars(query, vars);
            var user = mappingProcessor.fromDgraphNode(response.getJson().toStringUtf8(), User.class);
            return Optional.of(user);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.empty();
    }

    @Override
    public User save(User user) {
        try (var txn = dgraphClient.newTransaction()) {
            try {
                var jsonReq = mappingProcessor.toDgraphNode(user);
                var mutation = DgraphProto.Mutation.newBuilder()
                        .setSetJson(ByteString.copyFromUtf8(jsonReq))
                        .build();
                txn.mutate(mutation);
                txn.commit();
                return user;
            } catch (TxnException | JsonProcessingException e) {
                throw new RuntimeException(e);
            } finally {
                txn.discard();
            }
        }
    }

    @Override
    public UserCredential findUserCredential(String id) {
        return null;
    }
}
