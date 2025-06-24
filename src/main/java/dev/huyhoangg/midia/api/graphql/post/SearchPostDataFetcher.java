package dev.huyhoangg.midia.api.graphql.post;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import dev.huyhoangg.midia.business.search.SearchService;
import dev.huyhoangg.midia.domain.model.post.Post;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
@DgsComponent
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PACKAGE, makeFinal = true)
public class SearchPostDataFetcher {
    SearchService sSrv;

    @DgsQuery
    public Optional<Post> searchPost(String params) {
        log.info("SearchPostDataFetcher params: {}", params);
        return sSrv.searchPostByKeyword(params);
    }
}
