package dev.huyhoangg.midia.business.search;

import dev.huyhoangg.midia.domain.model.post.Post;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.repository.post.SearchPostRepository;
import dev.huyhoangg.midia.domain.repository.user.SearchUserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Lazy
@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SearchServiceImpl implements SearchService {
    SearchUserRepository sRepo;

    @Override
    public List<Optional<User>> searchUserByKeyword(String kw) {
        log.info("searchUserByKeyword");
        List<Optional<User>> list = sRepo.findUserByUserNameContaining(kw);
        return list.isEmpty() ? sRepo.findUserByProfileFullNameContaining(kw) : list;
    }
}
