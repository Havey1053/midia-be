package dev.huyhoangg.midia.infrastructure.db.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.huyhoangg.midia.dgraph.processor.DgraphMappingProcessor;
import dev.huyhoangg.midia.dgraph.query.QueryBuilder;
import dev.huyhoangg.midia.dgraph.query.QueryParamType;
import dev.huyhoangg.midia.dgraph.query.QueryParams;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.repository.user.SearchUserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class DgraphSearchUserRepository implements SearchUserRepository {
    DgraphMappingProcessor mp;
    DgraphTemplate template;
    ObjectMapper mapper;

    /**
     * <p>Expected:</p>
     * <pre>
     * {
     *         findUser(func: has(user.user_name)) @filter(regexp(user.user_name, /username2/)) {
     *             uid
     *             user.user_name
     *         }
     * }
     * </pre>
     * <p>Sample:</p>
     * <pre>
     * query "queryName"("queryParams": "QueryParamType", "queryParams": "QueryParamType") {
     *   q(func: type("forType"), first: 1, offset: 0) @filter(eq("filter...(firstParam)", "filter...(secondParam)")) {
     *       uid
     *       id
     *       user.user_name
     *       ...remaining predicates
     *       }
     *   }
     * </pre>
     */
    @Override
    public Optional<User> findUserByUserNameContaining(String kw) {
        var query = QueryBuilder.builder()
                .queryName("user_containing_keyword")
                .queryParams(new QueryParams("$keyword", QueryParamType.STRING))
                .forType(User.class)
                .filterRegexp("user.user_name", "$keyword")
                .fetchUidOnly(true)
                .build();
        return template.executeReadOnlyQueryReturnOptional(txn -> {
            var vars = Collections.singletonMap("$keyword", kw);
            var response = txn.queryWithVars(query, vars);
            var result = mp.fromDefaultQueryResponse(response.getJson().toStringUtf8(), User.class);
            return result.iterator().next();
        });
    }

    @Override
    public Optional<? extends User> findUserByProfileFullNameContaining(String kw) {
        return Optional.empty();
    }
}
