package dev.huyhoangg.midia.infrastructure.db.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.huyhoangg.midia.dgraph.processor.DgraphMappingProcessor;
import dev.huyhoangg.midia.dgraph.query.QueryBuilder;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.repository.user.SearchUserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Repository
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DgraphSearchUserRepository implements SearchUserRepository {
    DgraphMappingProcessor mp;
    DgraphTemplate template;
    ObjectMapper mapper;

    /**
     * <p>Expected:</p>
     * <pre>
     * {
     *         findUser(func: type(User)) @filter(regexp(user.user_name, /username2/)) {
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
    public List<Optional<User>> findUserByUserNameContaining(String kw) {
        log.info("findUserByUserNameContaining");

        var query = QueryBuilder.builder()
                .queryName("user_containing_keyword")
                .forType(User.class)
                .filterRegexp("user.user_name", kw)
                .build();

        log.info("query: {}", query);

        return template.executeReadOnlyQueryReturnList(txn -> {
            var response = txn.query(query);
            log.info("response: {}", response.getJson().toStringUtf8());
            List<User> users = new ArrayList<>(mp.fromDefaultQueryResponse(response.getJson().toStringUtf8(), User.class));
            return users.stream()
                    .map(Optional::ofNullable)
                    .toList();
        });
    }


    @Override
    public List<Optional<User>> findUserByProfileFullNameContaining(String kw) {
        log.info("findUserByProfileFullNameContaining");
        return null;
    }
}
