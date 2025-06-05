package dev.huyhoangg.midia.business.user;

import dev.huyhoangg.midia.codegen.types.RegisterUserInput;
import dev.huyhoangg.midia.codegen.types.RegisterUserResp;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.model.user.UserCredential;
import dev.huyhoangg.midia.domain.model.user.UserProfile;
import dev.huyhoangg.midia.domain.model.user.UserStats;
import dev.huyhoangg.midia.domain.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserCommonServiceImpl implements UserCommonService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public RegisterUserResp registerUser(RegisterUserInput input) {
        if (userRepository.existsByEmail(input.getEmail())) throw new IllegalArgumentException("Email already exists");
        var userProfile = UserProfile.builder()
                .fullName(input.getFirstName() + " " + input.getLastName())
                .birthDate(LocalDate.parse(input.getDob()))
                .build();
        var userStats = new UserStats();
        var userCredential = new UserCredential(input.getEmail(), passwordEncoder.encode(input.getPassword()));
        var user = User.builder()
                .id(UUID.randomUUID().toString())
                .profile(userProfile)
                .credential(userCredential)
                .stats(userStats)
                .build();
        userRepository.save(user);
        return RegisterUserResp.newBuilder().id(user.getId()).message("User registered successfully").build();
    }

    @Override
    public dev.huyhoangg.midia.codegen.types.UserProfile getUserProfile(String userId) {
        return null;
    }
}
