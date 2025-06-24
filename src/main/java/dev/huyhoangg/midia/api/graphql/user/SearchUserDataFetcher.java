package dev.huyhoangg.midia.api.graphql.user;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import dev.huyhoangg.midia.business.search.SearchService;
import dev.huyhoangg.midia.domain.model.user.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@DgsComponent
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PACKAGE, makeFinal = true)
@Slf4j
public class SearchUserDataFetcher {
    SearchService sSrv;

    @DgsQuery
    public Optional<User> searchUser(@InputArgument String params) {
        log.info("SearchUserDataFetcher params: {}", params);
        return sSrv.searchUserByKeyword(params);
    }
}
