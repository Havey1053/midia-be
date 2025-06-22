package dev.huyhoangg.midia.business.user;

import dev.huyhoangg.midia.domain.event.UserEmailVerificationPayload;
import dev.huyhoangg.midia.codegen.types.RegisterUserInput;
import dev.huyhoangg.midia.codegen.types.RegisterUserResp;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.model.user.UserProfile;
import dev.huyhoangg.midia.domain.model.user.UserStats;
import dev.huyhoangg.midia.domain.repository.user.RoleRepository;
import dev.huyhoangg.midia.domain.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Lazy
public class UserCommonServiceImpl implements UserCommonService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserEventProducer userEventProducer;
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public RegisterUserResp registerUser(RegisterUserInput input) {
        if (userRepository.existsByUsername(input.getUsername())) throw new IllegalArgumentException("Username exists");
        if (userRepository.existsByEmail(input.getEmail())) throw new IllegalArgumentException("Email already taken");
        var userDob = input.getDob();
        if (userDob != null && !userDob.isBefore(LocalDate.now().minusYears(12))) {
            throw new IllegalArgumentException("User must be at least 12 years old");
        }
        var role = roleRepository.findByName("USER").orElseThrow(() -> new RuntimeException("Role User not available"));
        var userProfile = UserProfile.builder()
                .fullName(input.getFirstName() + " " + input.getLastName())
                .birthDate(userDob)
                .build();
        var user = User.builder()
                .id(UUID.randomUUID().toString())
                .username(input.getUsername())
                .profile(userProfile)
                .email(input.getEmail())
                .password(passwordEncoder.encode(input.getPassword()))
                .role(role)
                .stats(new UserStats())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        userRepository.save(user);
        userEventProducer.produceUserEmailVerifiedEvent(new UserEmailVerificationPayload(
                user.getUsername(),
                user.getEmail(),
                userProfile.getFullName()
        ));
        return RegisterUserResp.newBuilder().id(user.getId()).message("User registered successfully").build();
    }

    @Override
    public dev.huyhoangg.midia.codegen.types.UserProfile getUserProfile(String userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(UserNotExistsException::new);
        return dev.huyhoangg.midia.codegen.types.UserProfile
                .newBuilder()
                .build();
    }

    @Override
    public dev.huyhoangg.midia.codegen.types.User getMyInfo() {
        var context = SecurityContextHolder.getContext();
        var username = context.getAuthentication().getName();

        var user = userRepository.findByUsername(username).orElseThrow(UserNotExistsException::new);
        return dev.huyhoangg.midia.codegen.types.User.newBuilder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole().getName())
                .email(user.getEmail())
                .build();
    }

    @Override
    public boolean verifyEmail(String token) {
        var res = redisTemplate.opsForValue().get(token);
        return res != null && !res.isBlank();
    }

    @Override
    public String getCurrentUserUid() {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            if (username == null || username.trim().isEmpty()) {
                throw new RuntimeException("Username cannot be null or empty");
            }

            var user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found for username: " + username));

            String uid = user.getUid();
            if (uid == null || uid.trim().isEmpty()) {
                throw new RuntimeException("User UID not found for username: " + username);
            }

            return uid;
        } catch (Exception e) {
            throw new RuntimeException("Failed to get current user UID: " + e.getMessage(), e);
        }
    }

}
