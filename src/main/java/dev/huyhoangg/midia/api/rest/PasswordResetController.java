package dev.huyhoangg.midia.api.rest;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;

import dev.huyhoangg.midia.business.email.EmailService;
import dev.huyhoangg.midia.domain.repository.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/api")
public class PasswordResetController {
    @Autowired
    private EmailService emailService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${reset-password.url}")
    private String resetPasswordUrl;

    @Value("${reset-password.valid-duration}")
    private long validDuration;

    @PostMapping("/send-reset-email")
    public ResponseEntity<?> sendResetEmail(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        var user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "message", "User not found"));
        }
        String resetToken = UUID.randomUUID().toString();
        // Lưu resetToken vào Redis với key: "reset-password:<userId>", value: resetToken
        redisTemplate.opsForValue().set("reset-password:" + user.getId(), resetToken, validDuration, TimeUnit.SECONDS);
        String url = resetPasswordUrl + "?userId=" + user.getId() + "&resetToken=" + resetToken;
        emailService.sendResetPasswordEmail(email, url);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/check-email-exists")
    public ResponseEntity<?> checkEmailExists(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        boolean exists = userRepository.findByEmail(email).isPresent();
        return ResponseEntity.ok(Map.of("exists", exists));
    }

}