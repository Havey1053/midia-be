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

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Lazy
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SearchServiceImpl implements SearchService {
//    SearchUserRepository sRepo;
//    SearchPostRepository pRepo;

    @Override
    public Optional<User> searchUserByKeyword(String kw) {
        log.info("searchUserByKeyword");
//        return sRepo.findUserByUserNameContaining(kw)
//                .or(() -> sRepo.findUserByProfileFullNameContaining(kw));
        return Optional.empty();
    }

    @Override
    public Optional<Post> searchPostByKeyword(String kw) {
        log.info("searchPostByKeyword");
//        return pRepo.findPostByCaptionContaining(kw);
        return Optional.empty();
    }

}
